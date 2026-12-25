import argparse
import json
import os
from pathlib import Path

HERE = Path(__file__).resolve().parent
DATA_DIR = HERE / "data"
HF_CACHE_DIR = HERE / ".hf_cache"
OUT_DIR = HERE / "outputs"

DATA_DIR.mkdir(parents=True, exist_ok=True)
HF_CACHE_DIR.mkdir(parents=True, exist_ok=True)
OUT_DIR.mkdir(parents=True, exist_ok=True)

# Кэш HuggingFace храним локально в папке проекта
os.environ.setdefault("HF_HOME", str(HF_CACHE_DIR))
os.environ.setdefault("HF_DATASETS_CACHE", str(HF_CACHE_DIR / "datasets"))
os.environ.setdefault("TRANSFORMERS_CACHE", str(HF_CACHE_DIR / "transformers"))

import numpy as np
from datasets import Dataset, DatasetDict
import torch
from transformers import (
    AutoModelForSequenceClassification,
    AutoModelForTokenClassification,
    AutoTokenizer,
    DataCollatorForTokenClassification,
    DataCollatorWithPadding,
    Trainer,
    TrainingArguments,
    get_linear_schedule_with_warmup,
    set_seed,
)

DEFAULT_MODEL = "cointegrated/rubert-tiny2"
CLS_LABELS = ["NEG", "NEU", "POS"]
NER_LABELS = ["O", "B-PER", "I-PER", "B-ORG", "I-ORG", "B-LOC", "I-LOC"]


def ensure_sample_cls_file(path: Path) -> None:
    if path.exists():
        return
    rows = [
        {"text": "Отличная работа, модель обучилась быстро и точно.", "label": 2},
        {"text": "Очень полезный курс по обработке естественного языка.", "label": 2},
        {"text": "Удобный интерфейс и понятные примеры кода.", "label": 2},
        {"text": "Результат порадовал, метрики выросли после дообучения.", "label": 2},
        {"text": "Обычный текст без выраженной эмоциональной окраски.", "label": 1},
        {"text": "Скрипт запускается в консоли и сохраняет веса модели.", "label": 1},
        {"text": "Обработка заняла несколько секунд на локальном компьютере.", "label": 1},
        {"text": "Файл сохранён в указанную директорию на диске.", "label": 1},
        {"text": "Постоянно падает из-за нехватки памяти при обучении.", "label": 0},
        {"text": "Слишком долгая обработка без кэширования данных.", "label": 0},
        {"text": "Ошибка токенизации на длинных последовательностях.", "label": 0},
        {"text": "Модель переобучилась и плохо работает на новых примерах.", "label": 0},
    ]
    path.write_text(
        "\n".join(json.dumps(r, ensure_ascii=False) for r in rows),
        encoding="utf-8",
    )


def ensure_sample_ner_file(path: Path) -> None:
    if path.exists():
        return
    rows = [
        {
            "tokens": ["Иван", "Петров", "поступил", "в", "БГУ", "в", "Минске", "."],
            "ner_tags": ["B-PER", "I-PER", "O", "O", "B-ORG", "O", "B-LOC", "O"],
        },
        {
            "tokens": ["Анна", "Смирнова", "работает", "в", "Яндексе", "в", "Москве", "."],
            "ner_tags": ["B-PER", "I-PER", "O", "O", "B-ORG", "O", "B-LOC", "O"],
        },
        {
            "tokens": ["Студент", "из", "Витебска", "приехал", "на", "конференцию", "в", "Минск", "."],
            "ner_tags": ["O", "O", "B-LOC", "O", "O", "O", "O", "B-LOC", "O"],
        },
        {
            "tokens": ["Елена", "Волкова", "выступила", "в", "Гродно", "."],
            "ner_tags": ["B-PER", "I-PER", "O", "O", "B-LOC", "O"],
        },
        {
            "tokens": ["Команда", "Сбера", "представила", "отчёт", "в", "Минске", "."],
            "ner_tags": ["O", "B-ORG", "O", "O", "O", "B-LOC", "O"],
        },
        {
            "tokens": ["Сергей", "Морозов", "учится", "в", "БНТУ", "."],
            "ner_tags": ["B-PER", "I-PER", "O", "O", "B-ORG", "O"],
        },
    ]
    path.write_text(
        "\n".join(json.dumps(r, ensure_ascii=False) for r in rows),
        encoding="utf-8",
    )


def load_cls_dataset(custom_path: str | None) -> DatasetDict:
    data_path = Path(custom_path) if custom_path else (DATA_DIR / "sample_cls.jsonl")
    if not custom_path:
        ensure_sample_cls_file(data_path)
    if not data_path.exists():
        raise FileNotFoundError(f"Не найден файл датасета: {data_path}")

    items = [
        json.loads(line)
        for line in data_path.read_text(encoding="utf-8").splitlines()
        if line.strip()
    ]
    split_idx = max(1, int(len(items) * 0.75))
    train_items = items[:split_idx]
    val_items = items[split_idx:] if split_idx < len(items) else items[-2:]

    return DatasetDict({
        "train": Dataset.from_dict({
            "text": [x["text"] for x in train_items],
            "label": [int(x["label"]) for x in train_items],
        }),
        "validation": Dataset.from_dict({
            "text": [x["text"] for x in val_items],
            "label": [int(x["label"]) for x in val_items],
        }),
    })


def load_ner_dataset(custom_path: str | None) -> DatasetDict:
    data_path = Path(custom_path) if custom_path else (DATA_DIR / "sample_ner.jsonl")
    if not custom_path:
        ensure_sample_ner_file(data_path)
    if not data_path.exists():
        raise FileNotFoundError(f"Не найден файл датасета: {data_path}")

    label2id = {lbl: i for i, lbl in enumerate(NER_LABELS)}
    items = [
        json.loads(line)
        for line in data_path.read_text(encoding="utf-8").splitlines()
        if line.strip()
    ]
    split_idx = max(1, int(len(items) * 0.7))
    train_items = items[:split_idx]
    val_items = items[split_idx:] if split_idx < len(items) else items[-2:]

    def encode_tags(tags: list) -> list[int]:
        return [label2id[t] if isinstance(t, str) else int(t) for t in tags]

    return DatasetDict({
        "train": Dataset.from_dict({
            "tokens": [x["tokens"] for x in train_items],
            "ner_tags": [encode_tags(x["ner_tags"]) for x in train_items],
        }),
        "validation": Dataset.from_dict({
            "tokens": [x["tokens"] for x in val_items],
            "ner_tags": [encode_tags(x["ner_tags"]) for x in val_items],
        }),
    })


class LinearWarmupTrainer(Trainer):
    """Явно создаёт линейный планировщик с разогревом через get_linear_schedule_with_warmup."""

    def __init__(self, *args, warmup_ratio: float = 0.1, **kwargs):
        super().__init__(*args, **kwargs)
        self.warmup_ratio = warmup_ratio

    def create_scheduler(self, num_training_steps: int, optimizer=None):
        opt = optimizer if optimizer is not None else self.optimizer
        num_warmup_steps = int(num_training_steps * self.warmup_ratio)
        self.lr_scheduler = get_linear_schedule_with_warmup(
            opt,
            num_warmup_steps=num_warmup_steps,
            num_training_steps=num_training_steps,
        )
        return self.lr_scheduler


def train_classification(args: argparse.Namespace) -> None:
    label2id = {lbl: i for i, lbl in enumerate(CLS_LABELS)}
    id2label = {i: lbl for i, lbl in enumerate(CLS_LABELS)}

    tokenizer = AutoTokenizer.from_pretrained(args.model_name, cache_dir=str(HF_CACHE_DIR))
    model = AutoModelForSequenceClassification.from_pretrained(
        args.model_name,
        num_labels=len(CLS_LABELS),
        id2label=id2label,
        label2id=label2id,
        cache_dir=str(HF_CACHE_DIR),
    )

    if args.freeze_encoder:
        base_encoder = getattr(model, "bert", None) or getattr(model, base_model_prefix := "bert", None)
        if base_encoder is not None:
            for param in base_encoder.parameters():
                param.requires_grad = False

    dataset = load_cls_dataset(args.data_file)

    def tokenize_batch(batch):
        return tokenizer(
            batch["text"],
            truncation=True,
            max_length=args.max_length,
        )

    tokenized = dataset.map(tokenize_batch, batched=True)
    collator = DataCollatorWithPadding(tokenizer=tokenizer)

    def compute_metrics(eval_pred):
        logits, labels = eval_pred
        preds = np.argmax(logits, axis=-1)
        acc = float((preds == labels).mean()) if len(labels) else 0.0
        return {"accuracy": round(acc, 4)}

    run_dir = OUT_DIR / "cls"
    training_args = TrainingArguments(
        output_dir=str(run_dir),
        learning_rate=args.lr,
        per_device_train_batch_size=args.batch_size,
        per_device_eval_batch_size=args.batch_size,
        num_train_epochs=args.epochs,
        weight_decay=0.01,
        eval_strategy="epoch",
        save_strategy="no",
        logging_steps=1,
        use_cpu=not torch.cuda.is_available(),
        report_to="none",
    )

    trainer = LinearWarmupTrainer(
        model=model,
        args=training_args,
        train_dataset=tokenized["train"],
        eval_dataset=tokenized["validation"],
        processing_class=tokenizer,
        data_collator=collator,
        compute_metrics=compute_metrics,
        warmup_ratio=0.1,
    )

    trainer.train()
    metrics = trainer.evaluate()
    save_path = run_dir / "final_model"
    trainer.save_model(str(save_path))
    tokenizer.save_pretrained(str(save_path))

    print("\n=== РЕЗУЛЬТАТЫ КЛАССИФИКАЦИИ ТЕКСТОВ (ВАРИАНТ 1) ===")
    print("Метрики на валидации:", metrics)
    print(f"Модель сохранена в: {save_path}")

    sample = "Отличный результат после дообучения модели BERT."
    enc = tokenizer(sample, return_tensors="pt", truncation=True, max_length=args.max_length)
    enc = {k: v.to(model.device) for k, v in enc.items()}
    model.eval()
    with torch.no_grad():
        logits = model(**enc).logits
        pred_id = int(torch.argmax(logits, dim=-1).item())
    print(f"Пример: «{sample}» -> класс {id2label[pred_id]}")


def train_ner(args: argparse.Namespace) -> None:
    label2id = {lbl: i for i, lbl in enumerate(NER_LABELS)}
    id2label = {i: lbl for i, lbl in enumerate(NER_LABELS)}

    tokenizer = AutoTokenizer.from_pretrained(args.model_name, cache_dir=str(HF_CACHE_DIR))
    model = AutoModelForTokenClassification.from_pretrained(
        args.model_name,
        num_labels=len(NER_LABELS),
        id2label=id2label,
        label2id=label2id,
        cache_dir=str(HF_CACHE_DIR),
    )

    if args.freeze_encoder:
        base_encoder = getattr(model, "bert", None)
        if base_encoder is not None:
            for param in base_encoder.parameters():
                param.requires_grad = False

    dataset = load_ner_dataset(args.data_file)

    def tokenize_and_align_labels(batch):
        tokenized_inputs = tokenizer(
            batch["tokens"],
            truncation=True,
            is_split_into_words=True,
            max_length=args.max_length,
        )
        aligned_labels = []
        for i, labels in enumerate(batch["ner_tags"]):
            word_ids = tokenized_inputs.word_ids(batch_index=i)
            prev_word_idx = None
            label_ids = []
            for word_idx in word_ids:
                if word_idx is None:
                    label_ids.append(-100)
                elif word_idx != prev_word_idx:
                    label_ids.append(labels[word_idx])
                else:
                    label_ids.append(labels[word_idx])
                prev_word_idx = word_idx
            aligned_labels.append(label_ids)
        tokenized_inputs["labels"] = aligned_labels
        return tokenized_inputs

    tokenized = dataset.map(tokenize_and_align_labels, batched=True)
    collator = DataCollatorForTokenClassification(tokenizer=tokenizer)

    def compute_metrics(eval_pred):
        logits, labels = eval_pred
        preds = np.argmax(logits, axis=-1)
        correct = 0
        total = 0
        for p_row, l_row in zip(preds, labels):
            for p_val, l_val in zip(p_row, l_row):
                if l_val != -100:
                    total += 1
                    if int(p_val) == int(l_val):
                        correct += 1
        return {"token_accuracy": round(correct / total, 4) if total else 0.0}

    run_dir = OUT_DIR / "ner"
    training_args = TrainingArguments(
        output_dir=str(run_dir),
        learning_rate=args.lr,
        per_device_train_batch_size=args.batch_size,
        per_device_eval_batch_size=args.batch_size,
        num_train_epochs=args.epochs,
        weight_decay=0.01,
        eval_strategy="epoch",
        save_strategy="no",
        logging_steps=1,
        use_cpu=not torch.cuda.is_available(),
        report_to="none",
    )

    trainer = LinearWarmupTrainer(
        model=model,
        args=training_args,
        train_dataset=tokenized["train"],
        eval_dataset=tokenized["validation"],
        processing_class=tokenizer,
        data_collator=collator,
        compute_metrics=compute_metrics,
        warmup_ratio=0.1,
    )

    trainer.train()
    metrics = trainer.evaluate()
    save_path = run_dir / "final_model"
    trainer.save_model(str(save_path))
    tokenizer.save_pretrained(str(save_path))

    print("\n=== РЕЗУЛЬТАТЫ NER / КЛАССИФИКАЦИИ ТОКЕНОВ (ВАРИАНТ 2) ===")
    print("Метрики на валидации:", metrics)
    print(f"Модель сохранена в: {save_path}")

    words = ["Мария", "Соколова", "работает", "в", "БГУ", "в", "Минске", "."]
    enc = tokenizer(
        words,
        is_split_into_words=True,
        return_tensors="pt",
        truncation=True,
        max_length=args.max_length,
    )
    word_ids = enc.word_ids(batch_index=0)
    enc_tensors = {k: v.to(model.device) for k, v in enc.items()}
    model.eval()
    with torch.no_grad():
        preds = torch.argmax(model(**enc_tensors).logits, dim=-1)[0].cpu().tolist()

    print("Предсказания по словам (BIO):")
    seen_words = set()
    for tok_idx, w_idx in enumerate(word_ids):
        if w_idx is not None and w_idx not in seen_words:
            seen_words.add(w_idx)
            print(f"  {words[w_idx]:<18} -> {id2label[preds[tok_idx]]}")


def main() -> None:
    parser = argparse.ArgumentParser(description="Fine-tuning BERT (РГР №4, часть 2)")
    parser.add_argument(
        "--task",
        choices=["cls", "ner"],
        required=True,
        help="cls — классификация текстов (вариант 1), ner — NER (вариант 2)",
    )
    parser.add_argument(
        "--model-name",
        default=DEFAULT_MODEL,
        help="Модель HuggingFace (например, cointegrated/rubert-tiny2 или DeepPavlov/rubert-base-cased)",
    )
    parser.add_argument("--max-length", type=int, default=128, choices=[128, 256, 512])
    parser.add_argument("--lr", type=float, default=3e-5, help="Learning rate (рекомендуемый диапазон 2e-5..5e-5)")
    parser.add_argument("--epochs", type=int, default=3)
    parser.add_argument("--batch-size", type=int, default=4)
    parser.add_argument("--data-file", default=None, help="Путь к своему .jsonl файлу")
    parser.add_argument("--freeze-encoder", action="store_true", help="Заморозить базовый энкодер BERT и учить только голову")
    parser.add_argument("--seed", type=int, default=42)
    args = parser.parse_args()

    set_seed(args.seed)
    if args.task == "cls":
        train_classification(args)
    else:
        train_ner(args)


if __name__ == "__main__":
    main()