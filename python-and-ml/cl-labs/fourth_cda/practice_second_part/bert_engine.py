import json
import os
import random
import time
from pathlib import Path

HERE = Path(__file__).resolve().parent
DATA_DIR = HERE / "data"
HF_CACHE_DIR = HERE / ".hf_cache"
OUT_DIR = HERE / "outputs"
MODEL_SAVE_DIR = OUT_DIR / "cls_model"
SUMMARY_PATH = OUT_DIR / "bert_cls_summary.json"
DATASET_PATH = DATA_DIR / "sample_cls.jsonl"

DATA_DIR.mkdir(parents=True, exist_ok=True)
HF_CACHE_DIR.mkdir(parents=True, exist_ok=True)
OUT_DIR.mkdir(parents=True, exist_ok=True)

os.environ.setdefault("HF_HOME", str(HF_CACHE_DIR))
os.environ.setdefault("HF_DATASETS_CACHE", str(HF_CACHE_DIR / "datasets"))
os.environ.setdefault("TRANSFORMERS_CACHE", str(HF_CACHE_DIR / "transformers"))

import numpy as np
from datasets import Dataset, DatasetDict
import torch
from transformers import (
    AutoModelForSequenceClassification,
    AutoTokenizer,
    DataCollatorWithPadding,
    Trainer,
    TrainingArguments,
    get_linear_schedule_with_warmup,
    set_seed,
)

DEFAULT_MODEL = "cointegrated/rubert-tiny2"
CLS_LABELS = ["Негативный (NEG)", "Нейтральный (NEU)", "Позитивный (POS)"]

_infer_cache: dict[str, tuple] = {}


def _default_rows() -> list[dict]:
    neg = [
        "очень плохо",
        "ужасный результат, всё работает не так как нужно",
        "постоянно падает из-за нехватки оперативной памяти",
        "слишком долгая обработка текста без кэширования результатов",
        "ошибка токенизации на длинных последовательностях выше лимита",
        "модель переобучилась и плохо работает на новых примерах",
        "неудачный подбор скорости обучения разрушил предобученные веса",
        "программа зависает при повторной загрузке тяжёлого архива",
        "точность на валидации нулевая, классификация ошибается",
        "функция потерь растёт от эпохи к эпохе вместо снижения",
        "скрипт выдаёт исключение при запуске в виртуальном окружении",
        "интерфейс неудобный и постоянно показывает ошибки сервера",
        "результаты предсказаний полностью не совпадают со смыслом",
        "очень медленно работает на процессоре без видеокарты",
        "данные разбиты неудачно и модель угадывает случайный класс",
        "слабый результат, качество категорически не устраивает",
        "система постоянно сбоит и теряет сохранённые настройки",
        "плохо справляется даже с простыми примерами на русском языке",
    ]
    neu = [
        "обычный текст без выраженной эмоциональной окраски",
        "скрипт запускается в виртуальном окружении и сохраняет веса",
        "обработка заняла несколько секунд на локальном компьютере",
        "файл сохранён в указанную директорию на диске",
        "модель использует токенизатор AutoTokenizer и слой классификации",
        "длина входной последовательности ограничена параметром max_length",
        "датасет разделён на обучающую и валидационную выборки",
        "входной текст разбивается на подслова с добавлением [CLS] и [SEP]",
        "обучение выполняется в течение нескольких эпох с заданным шагом",
        "итоговая сводка записывается в формате JSON на диск",
        "веб-сервер запущен на локальном порту и принимает запросы",
        "таблица отображает значения метрик по каждой эпохе обучения",
        "словарь модели содержит фиксированное число токенов с тегами",
        "выборка перемешана перед разделением в заданном соотношении",
        "параметры задаются через выпадающие списки в боковой панели",
        "текст подаётся на вход энкодера после предварительной подготовки",
        "значение функции потерь вычисляется на каждом шаге проверки",
        "сохранённая модель загружается для проверки новых предложений",
    ]
    pos = [
        "очень хорошо",
        "отличная работа, модель обучилась быстро и точно",
        "очень полезный курс по обработке естественного языка",
        "удобный веб-интерфейс и понятные примеры кода на Python",
        "результат порадовал, метрики качества заметно выросли",
        "прекрасная реализация лабораторной работы, всё работает чётко",
        "алгоритм работает стабильно и быстро выдаёт точные предсказания",
        "кэширование отлично ускорило повторные запуски без потери качества",
        "модель уверенно определяет класс текста даже на новых примерах",
        "ошибка потерь плавно снижается, точность растёт от эпохи к эпохе",
        "всё запустилось с первого раза и показало отличный результат",
        "очень удачный подбор параметров, классификация работает отлично",
        "система аккуратно обрабатывает запросы и быстро отвечает",
        "высокая точность на проверке и адекватные вероятности классов",
        "проект хорошо структурирован и легко воспроизводится на другом ПК",
        "отличный результат после дообучения на размеченных примерах",
        "работа выполнена качественно, все требования задания соблюдены",
        "модель прекрасно справляется с анализом русских текстов",
    ]
    rows = [{"text": t, "label": 0} for t in neg]
    rows += [{"text": t, "label": 1} for t in neu]
    rows += [{"text": t, "label": 2} for t in pos]
    return rows


def ensure_sample_dataset(overwrite: bool = False) -> Path:
    rows = _default_rows()
    if overwrite or not DATASET_PATH.exists() or DATASET_PATH.stat().st_size == 0:
        DATASET_PATH.write_text(
            "\n".join(json.dumps(r, ensure_ascii=False) for r in rows),
            encoding="utf-8",
        )
        return DATASET_PATH

    existing = [
        line for line in DATASET_PATH.read_text(encoding="utf-8").splitlines() if line.strip()
    ]
    if len(existing) < 24:
        DATASET_PATH.write_text(
            "\n".join(json.dumps(r, ensure_ascii=False) for r in rows),
            encoding="utf-8",
        )
    return DATASET_PATH


def _stratified_split(items: list[dict], val_ratio: float = 0.25, seed: int = 42) -> tuple[list[dict], list[dict]]:
    if len(items) < 2:
        raise ValueError(
            f"В датасете слишком мало записей ({len(items)}). Нужно минимум 2 записи."
        )
    rng = random.Random(seed)
    by_label: dict[int, list[dict]] = {}
    for item in items:
        by_label.setdefault(int(item["label"]), []).append(item)

    train_items: list[dict] = []
    val_items: list[dict] = []
    for _, group in sorted(by_label.items()):
        shuffled = list(group)
        rng.shuffle(shuffled)
        if len(shuffled) >= 2:
            n_val = max(1, int(round(len(shuffled) * val_ratio)))
            n_val = min(n_val, len(shuffled) - 1)
            val_items.extend(shuffled[:n_val])
            train_items.extend(shuffled[n_val:])
        else:
            train_items.extend(shuffled)

    if not val_items and len(train_items) >= 2:
        val_items.append(train_items.pop())

    rng.shuffle(train_items)
    rng.shuffle(val_items)
    return train_items, val_items


def load_dataset_info() -> dict:
    path = ensure_sample_dataset(overwrite=False)
    valid_items: list[dict] = []
    for line in path.read_text(encoding="utf-8").splitlines():
        line = line.strip()
        if not line:
            continue
        obj = json.loads(line)
        lbl = int(obj["label"])
        txt = str(obj.get("text", "")).strip()
        if 0 <= lbl < len(CLS_LABELS) and txt:
            valid_items.append({"text": txt, "label": lbl})

    train_items, val_items = _stratified_split(valid_items, val_ratio=0.25, seed=42)
    return {
        "file": str(path),
        "total": len(valid_items),
        "train_size": len(train_items),
        "val_size": len(val_items),
        "labels": CLS_LABELS,
        "items": valid_items,
    }


class LinearWarmupTrainer(Trainer):
    def __init__(self, *args, warmup_ratio: float = 0.15, **kwargs):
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


def _recommended_lr(model_name: str, requested_lr: float) -> float:
    # Для тяжёлых базовых BERT-моделей на небольшом датасете безопаснее мягкий lr <= 2e-5
    if ("base" in model_name.lower() or "multilingual" in model_name.lower()) and requested_lr > 2e-5:
        return 2e-5
    return requested_lr


def train_bert_cls(
    model_name: str = DEFAULT_MODEL,
    max_length: int = 128,
    lr: float = 3e-5,
    epochs: int = 5,
    batch_size: int = 8,
    freeze_encoder: bool = False,
) -> dict:
    set_seed(42)
    ds_info = load_dataset_info()
    items = ds_info["items"]
    train_items, val_items = _stratified_split(items, val_ratio=0.25, seed=42)

    effective_lr = _recommended_lr(model_name, lr)
    effective_epochs = max(epochs, 5) if not freeze_encoder else epochs

    dataset = DatasetDict({
        "train": Dataset.from_dict({
            "text": [x["text"] for x in train_items],
            "label": [int(x["label"]) for x in train_items],
        }),
        "validation": Dataset.from_dict({
            "text": [x["text"] for x in val_items],
            "label": [int(x["label"]) for x in val_items],
        }),
    })

    label2id = {lbl: i for i, lbl in enumerate(CLS_LABELS)}
    id2label = {i: lbl for i, lbl in enumerate(CLS_LABELS)}

    tokenizer = AutoTokenizer.from_pretrained(model_name, cache_dir=str(HF_CACHE_DIR))
    model = AutoModelForSequenceClassification.from_pretrained(
        model_name,
        num_labels=len(CLS_LABELS),
        id2label=id2label,
        label2id=label2id,
        cache_dir=str(HF_CACHE_DIR),
    )

    if freeze_encoder:
        base = getattr(model, "bert", None)
        if base is not None:
            for p in base.parameters():
                p.requires_grad = False

    demo_text = train_items[0]["text"]
    sample_tokens = tokenizer.tokenize(demo_text)
    sample_ids = tokenizer.encode(demo_text, truncation=True, max_length=max_length)

    def tokenize_fn(batch):
        return tokenizer(batch["text"], truncation=True, max_length=max_length)

    tokenized = dataset.map(tokenize_fn, batched=True)
    collator = DataCollatorWithPadding(tokenizer=tokenizer)

    def compute_metrics(eval_pred):
        logits, labels = eval_pred
        logits_arr = np.asarray(logits)
        labels_arr = np.asarray(labels)
        if logits_arr.size == 0 or labels_arr.size == 0:
            return {"accuracy": 0.0}
        preds = np.argmax(logits_arr, axis=-1)
        acc = float((preds == labels_arr).mean())
        return {"accuracy": round(acc, 4)}

    run_dir = OUT_DIR / "runs"
    training_args = TrainingArguments(
        output_dir=str(run_dir),
        learning_rate=effective_lr,
        per_device_train_batch_size=max(1, min(batch_size, len(train_items))),
        per_device_eval_batch_size=max(1, min(batch_size, len(val_items))),
        num_train_epochs=effective_epochs,
        weight_decay=0.01,
        eval_strategy="epoch",
        save_strategy="epoch",
        save_total_limit=1,
        load_best_model_at_end=True,
        metric_for_best_model="eval_loss",
        greater_is_better=False,
        logging_steps=1,
        use_cpu=not torch.cuda.is_available(),
        report_to="none",
    )

    t0 = time.perf_counter()
    trainer = LinearWarmupTrainer(
        model=model,
        args=training_args,
        train_dataset=tokenized["train"],
        eval_dataset=tokenized["validation"],
        processing_class=tokenizer,
        data_collator=collator,
        compute_metrics=compute_metrics,
        warmup_ratio=0.15,
    )
    trainer.train()
    train_sec = round(time.perf_counter() - t0, 2)
    eval_metrics = trainer.evaluate()

    MODEL_SAVE_DIR.mkdir(parents=True, exist_ok=True)
    trainer.save_model(str(MODEL_SAVE_DIR))
    tokenizer.save_pretrained(str(MODEL_SAVE_DIR))
    _infer_cache.clear()

    epoch_logs = []
    for entry in trainer.state.log_history:
        if "eval_loss" in entry:
            epoch_logs.append({
                "epoch": round(float(entry.get("epoch", 0)), 1),
                "eval_loss": round(float(entry["eval_loss"]), 4),
                "eval_accuracy": round(float(entry.get("eval_accuracy", 0.0)), 4),
            })

    val_predictions = []
    model.eval()
    for row in val_items:
        res = predict_text(row["text"], max_length=max_length, model_obj=(tokenizer, model))
        true_lbl = CLS_LABELS[int(row["label"])]
        val_predictions.append({
            "text": row["text"],
            "true_label": true_lbl,
            "pred_label": res["label"],
            "confidence": res["confidence"],
            "correct": true_lbl == res["label"],
        })

    hidden_size = getattr(model.config, "hidden_size", 312)
    summary = {
        "variant": "Вариант 1 · Классификация текстов (BertForSequenceClassification)",
        "model_name": model_name,
        "hidden_size": hidden_size,
        "num_labels": len(CLS_LABELS),
        "labels": CLS_LABELS,
        "max_length": max_length,
        "learning_rate": effective_lr,
        "requested_lr": lr,
        "epochs": effective_epochs,
        "batch_size": batch_size,
        "freeze_encoder": freeze_encoder,
        "scheduler": "get_linear_schedule_with_warmup (warmup_ratio=0.15, best_model=eval_loss)",
        "loss_fn": "CrossEntropyLoss",
        "device": "CUDA" if torch.cuda.is_available() else "CPU",
        "train_time_sec": train_sec,
        "eval_loss": round(float(eval_metrics.get("eval_loss", 0.0)), 4),
        "eval_accuracy": round(float(eval_metrics.get("eval_accuracy", 0.0)), 4),
        "dataset": {
            "total": ds_info["total"],
            "train_size": ds_info["train_size"],
            "val_size": ds_info["val_size"],
        },
        "tokenization_demo": {
            "raw_text": demo_text,
            "subwords": sample_tokens,
            "input_ids": sample_ids,
            "decoded_with_special": tokenizer.decode(sample_ids),
        },
        "epoch_logs": epoch_logs,
        "val_predictions": val_predictions,
        "saved_model_dir": str(MODEL_SAVE_DIR),
    }
    SUMMARY_PATH.write_text(json.dumps(summary, ensure_ascii=False, indent=2), encoding="utf-8")
    return summary


def load_summary() -> dict | None:
    if not SUMMARY_PATH.exists():
        return None
    return json.loads(SUMMARY_PATH.read_text(encoding="utf-8"))


def predict_text(text: str, max_length: int = 128, model_obj=None) -> dict:
    if model_obj is not None:
        tokenizer, model = model_obj
    else:
        if not MODEL_SAVE_DIR.exists():
            raise FileNotFoundError("Сначала обучите модель кнопкой «Запустить дообучение BERT».")
        if "active" not in _infer_cache:
            tok = AutoTokenizer.from_pretrained(str(MODEL_SAVE_DIR))
            mdl = AutoModelForSequenceClassification.from_pretrained(str(MODEL_SAVE_DIR))
            mdl.eval()
            _infer_cache["active"] = (tok, mdl)
        tokenizer, model = _infer_cache["active"]

    enc = tokenizer(text, return_tensors="pt", truncation=True, max_length=max_length)
    enc = {k: v.to(model.device) for k, v in enc.items()}
    with torch.no_grad():
        logits = model(**enc).logits[0]
        probs = torch.softmax(logits, dim=-1).detach().cpu().numpy()

    pred_id = int(np.argmax(probs))
    pred_id = max(0, min(pred_id, len(CLS_LABELS) - 1))
    return {
        "text": text,
        "label": CLS_LABELS[pred_id],
        "confidence": round(float(probs[pred_id]), 4),
        "probabilities": [
            {"label": CLS_LABELS[i], "prob": round(float(p), 4)}
            for i, p in enumerate(probs)
        ],
    }