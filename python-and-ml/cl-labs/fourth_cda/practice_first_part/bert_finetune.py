import argparse
from pathlib import Path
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
    set_seed,
)

DEFAULT_MODEL = "cointegrated/rubert-tiny2"
NER_LABELS = ["O", "B-PER", "I-PER", "B-ORG", "I-ORG", "B-LOC", "I-LOC"]
CLS_LABELS = ["NEG", "NEU", "POS"]


def build_sample_cls_dataset() -> DatasetDict:
    samples = [
        ("Отличная работа, модель обучилась быстро и точно.", 2),
        ("Очень полезный курс по обработке естественного языка.", 2),
        ("Удобный интерфейс и понятные примеры кода.", 2),
        ("Результат порадовал, метрики выросли после дообучения.", 2),
        ("Обычный текст без выраженной эмоциональной окраски.", 1),
        ("Скрипт запускается в консоли и сохраняет веса модели.", 1),
        ("Обработка заняла несколько секунд на локальном компьютере.", 1),
        ("Файл сохранён в указанную директорию на диске.", 1),
        ("Постоянно падает из-за нехватки памяти при обучении.", 0),
        ("Слишком долгая обработка без кэширования данных.", 0),
        ("Ошибка токенизации на длинных последовательностях.", 0),
        ("Модель переобучилась и плохо работает на новых примерах.", 0),
    ]
    train_texts = [t for t, _ in samples[:9]]
    train_labels = [y for _, y in samples[:9]]
    val_texts = [t for t, _ in samples[9:]]
    val_labels = [y for _, y in samples[9:]]
    return DatasetDict({
        "train": Dataset.from_dict({"text": train_texts, "label": train_labels}),
        "validation": Dataset.from_dict({"text": val_texts, "label": val_labels}),
    })


def build_sample_ner_dataset() -> DatasetDict:
    # Токены по словам + BIO-теги
    data = [
        (["Иван", "Петров", "поступил", "в", "МГУ", "в", "Москве", "."],
         ["B-PER", "I-PER", "O", "O", "B-ORG", "O", "B-LOC", "O"]),
        (["Анна", "Смирнова", "работает", "в", "Яндексе", "в", "Санкт-Петербурге", "."],
         ["B-PER", "I-PER", "O", "O", "B-ORG", "O", "B-LOC", "O"]),
        (["Студент", "из", "Казани", "приехал", "на", "конференцию", "в", "КФУ", "."],
         ["O", "O", "B-LOC", "O", "O", "O", "O", "B-ORG", "O"]),
        (["Елена", "Волкова", "выступила", "в", "Новосибирске", "."],
         ["B-PER", "I-PER", "O", "O", "B-LOC", "O"]),
        (["Команда", "Сбера", "представила", "отчёт", "в", "Москве", "."],
         ["O", "B-ORG", "O", "O", "O", "B-LOC", "O"]),
        (["Сергей", "Морозов", "учится", "в", "МФТИ", "."],
         ["B-PER", "I-PER", "O", "O", "B-ORG", "O"]),
    ]
    label2id = {lbl: i for i, lbl in enumerate(NER_LABELS)}
    tokens = [d[0] for d in data]
    ner_tags = [[label2id[tag] for tag in d[1]] for d in data]
    return DatasetDict({
        "train": Dataset.from_dict({"tokens": tokens[:4], "ner_tags": ner_tags[:4]}),
        "validation": Dataset.from_dict({"tokens": tokens[4:], "ner_tags": ner_tags[4:]}),
    })


def run_classification(args: argparse.Namespace) -> None:
    label2id = {lbl: i for i, lbl in enumerate(CLS_LABELS)}
    id2label = {i: lbl for i, lbl in enumerate(CLS_LABELS)}

    tokenizer = AutoTokenizer.from_pretrained(args.model_name)
    model = AutoModelForSequenceClassification.from_pretrained(
        args.model_name,
        num_labels=len(CLS_LABELS),
        id2label=id2label,
        label2id=label2id,
    )

    dataset = build_sample_cls_dataset()

    def tokenize_fn(batch):
        return tokenizer(
            batch["text"],
            truncation=True,
            max_length=args.max_length,
        )

    tokenized = dataset.map(tokenize_fn, batched=True)
    collator = DataCollatorWithPadding(tokenizer=tokenizer)

    def compute_metrics(eval_pred):
        logits, labels = eval_pred
        preds = np.argmax(logits, axis=-1)
        acc = float((preds == labels).mean()) if len(labels) else 0.0
        return {"accuracy": round(acc, 4)}

    training_args = TrainingArguments(
        output_dir=str(Path(args.output_dir) / "cls"),
        learning_rate=args.lr,
        lr_scheduler_type="linear",
        warmup_ratio=0.1,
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

    trainer = Trainer(
        model=model,
        args=training_args,
        train_dataset=tokenized["train"],
        eval_dataset=tokenized["validation"],
        processing_class=tokenizer,
        data_collator=collator,
        compute_metrics=compute_metrics,
    )

    trainer.train()
    metrics = trainer.evaluate()
    print("Метрики классификации:", metrics)

    # Пример инференса
    sample = "Отличный результат после дообучения модели BERT."
    enc = tokenizer(sample, return_tensors="pt", truncation=True, max_length=args.max_length)
    enc = {k: v.to(model.device) for k, v in enc.items()}
    model.eval()
    with torch.no_grad():
        logits = model(**enc).logits
        pred_id = int(torch.argmax(logits, dim=-1).item())
    print(f"Текст: {sample} -> класс: {id2label[pred_id]}")


def run_ner(args: argparse.Namespace) -> None:
    label2id = {lbl: i for i, lbl in enumerate(NER_LABELS)}
    id2label = {i: lbl for i, lbl in enumerate(NER_LABELS)}

    tokenizer = AutoTokenizer.from_pretrained(args.model_name)
    model = AutoModelForTokenClassification.from_pretrained(
        args.model_name,
        num_labels=len(NER_LABELS),
        id2label=id2label,
        label2id=label2id,
    )

    dataset = build_sample_ner_dataset()

    def tokenize_and_align(batch):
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
                    # Для сабтокенов внутри слова сохраняем метку (или -100 при строгом BIO)
                    label_ids.append(labels[word_idx])
                prev_word_idx = word_idx
            aligned_labels.append(label_ids)
        tokenized_inputs["labels"] = aligned_labels
        return tokenized_inputs

    tokenized = dataset.map(tokenize_and_align, batched=True)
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

    training_args = TrainingArguments(
        output_dir=str(Path(args.output_dir) / "ner"),
        learning_rate=args.lr,
        lr_scheduler_type="linear",
        warmup_ratio=0.1,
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

    trainer = Trainer(
        model=model,
        args=training_args,
        train_dataset=tokenized["train"],
        eval_dataset=tokenized["validation"],
        processing_class=tokenizer,
        data_collator=collator,
        compute_metrics=compute_metrics,
    )

    trainer.train()
    metrics = trainer.evaluate()
    print("Метрики NER:", metrics)

    words = ["Мария", "Соколова", "работает", "в", "ВШЭ", "в", "Москве", "."]
    enc = tokenizer(words, is_split_into_words=True, return_tensors="pt", truncation=True, max_length=args.max_length)
    word_ids = enc.word_ids(batch_index=0)
    enc_tensors = {k: v.to(model.device) for k, v in enc.items()}
    model.eval()
    with torch.no_grad():
        preds = torch.argmax(model(**enc_tensors).logits, dim=-1)[0].cpu().tolist()

    print("Предсказания NER по словам:")
    seen_words = set()
    for tok_idx, w_idx in enumerate(word_ids):
        if w_idx is not None and w_idx not in seen_words:
            seen_words.add(w_idx)
            print(f"  {words[w_idx]:<18} -> {id2label[preds[tok_idx]]}")


def main() -> None:
    parser = argparse.ArgumentParser(description="Fine-tuning BERT (РГР №4, часть 2)")
    parser.add_argument("--task", choices=["cls", "ner"], required=True, help="cls — классификация, ner — NER")
    parser.add_argument("--model-name", default=DEFAULT_MODEL, help="Модель HuggingFace")
    parser.add_argument("--max-length", type=int, default=128, choices=[128, 256, 512])
    parser.add_argument("--lr", type=float, default=3e-5, help="Learning rate (обычно 2e-5..5e-5)")
    parser.add_argument("--epochs", type=int, default=3)
    parser.add_argument("--batch-size", type=int, default=4)
    parser.add_argument("--output-dir", default="bert_outputs")
    parser.add_argument("--seed", type=int, default=42)
    args = parser.parse_args()

    set_seed(args.seed)
    if args.task == "cls":
        run_classification(args)
    else:
        run_ner(args)


if __name__ == "__main__":
    main()