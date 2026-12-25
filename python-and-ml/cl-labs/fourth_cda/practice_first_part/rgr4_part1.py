import os
import re
import time
import zipfile
from pathlib import Path

import gensim
from gensim.models import KeyedVectors, Word2Vec
import nltk
from nltk.corpus import stopwords
import pymorphy3


# ==============================================================================
# 1. ПУТИ И ПАРАМЕТРЫ
# ==============================================================================
INPUT_TEXT_PATH = Path(r"D:\Important\Labs\CL_labs\first_cda\practice\data\ru.txt")
WORK_DIR = Path(r"D:\Important\Labs\CL_labs\fourth_cda\theory")
PREPROCESSED_PATH = WORK_DIR / "preprocessed_ru.txt"
ZIP_MODEL_PATH = WORK_DIR / "180.zip"
EXTRACTED_MODEL_DIR = WORK_DIR / "model_180"

TARGET_WORDS = [
    "день_NOUN",
    "ночь_NOUN",
    "семантика_NOUN",
    "студент_NOUN",
    "студент_ADJ",
]


def ensure_nltk_stopwords() -> set[str]:
    try:
        return set(stopwords.words("russian"))
    except LookupError:
        nltk.download("stopwords", quiet=True)
        return set(stopwords.words("russian"))


def map_pos_to_ud(pos: str | None) -> str:
    """Перевод тегов OpenCorpora (pymorphy3) в формат POS-тегов RusVectōrēs / UPOS."""
    mapping = {
        "NOUN": "NOUN",
        "NPRO": "PRON",
        "ADJF": "ADJ",
        "ADJS": "ADJ",
        "COMP": "ADV",
        "VERB": "VERB",
        "INFN": "VERB",
        "PRTF": "ADJ",
        "PRTS": "ADJ",
        "GRND": "VERB",
        "NUMR": "NUM",
        "ADVB": "ADV",
        "PREP": "ADP",
        "CONJ": "CCONJ",
        "PRCL": "PART",
        "INTJ": "INTJ",
    }
    return mapping.get(pos or "", "X")


# ==============================================================================
# 2. ПРЕДОБРАБОТКА ТЕКСТА
# ==============================================================================
def preprocess_corpus(input_path: Path, output_path: Path) -> list[list[str]]:
    if not input_path.exists():
        raise FileNotFoundError(f"Не найден исходный файл: {input_path}")

    output_path.parent.mkdir(parents=True, exist_ok=True)
    stop_words = ensure_nltk_stopwords()
    morph = pymorphy3.MorphAnalyzer()

    raw_text = input_path.read_text(encoding="utf-8", errors="ignore")
    # Разбиваем на условные предложения/строки, чтобы сохранить структуру корпуса
    lines = [line.strip() for line in raw_text.splitlines() if line.strip()]

    sentences: list[list[str]] = []
    processed_lines: list[str] = []

    for line in lines:
        tokens = re.findall(r"[А-Яа-яЁё]+(?:-[А-Яа-яЁё]+)*", line.lower())
        tagged_tokens: list[str] = []

        for tok in tokens:
            if tok in stop_words or len(tok) < 2:
                continue
            parsed = morph.parse(tok)
            if not parsed:
                continue
            best = parsed[0]
            lemma = best.normal_form.lower()
            if lemma in stop_words or len(lemma) < 2:
                continue
            ud_pos = map_pos_to_ud(best.tag.POS)
            tagged_tokens.append(f"{lemma}_{ud_pos}")

        if tagged_tokens:
            sentences.append(tagged_tokens)
            processed_lines.append(" ".join(tagged_tokens))

    full_processed_text = "\n".join(processed_lines)
    output_path.write_text(full_processed_text, encoding="utf-8")

    print("=== ОБРАБОТАННЫЙ ТЕКСТ (фрагмент первых 50 токенов) ===")
    preview_tokens = [tok for sent in sentences[:5] for tok in sent][:50]
    print(" ".join(preview_tokens))
    print(f"\nСохранено в файл: {output_path}")
    print(f"Всего предложений/строк: {len(sentences)}, всего токенов: {sum(len(s) for s in sentences)}\n")
    return sentences


# ==============================================================================
# 3. ТРЕНИРОВКА CBOW И SKIP-GRAM И СРАВНЕНИЕ
# ==============================================================================
def train_and_compare_models(sentences: list[list[str]]) -> None:
    assert tuple(int(x) for x in gensim.__version__.split(".")[:2]) >= (3, 7), (
        f"Требуется gensim >= 3.7.0, текущая версия: {gensim.__version__}"
    )

    # Модель 1: CBOW (sg=0), размерность 500, окно 10, min_count=2
    t0 = time.perf_counter()
    model_cbow = Word2Vec(
        sentences=sentences,
        vector_size=500,
        window=10,
        min_count=2,
        sg=0,
        workers=os.cpu_count() or 4,
        epochs=10,
        seed=42,
    )
    cbow_time = time.perf_counter() - t0

    # Модель 2: Skip-gram (sg=1), размерность 300, окно 10, min_count=2
    t0 = time.perf_counter()
    model_sg = Word2Vec(
        sentences=sentences,
        vector_size=300,
        window=10,
        min_count=2,
        sg=1,
        workers=os.cpu_count() or 4,
        epochs=10,
        seed=42,
    )
    sg_time = time.perf_counter() - t0

    vocab_cbow = len(model_cbow.wv)
    vocab_sg = len(model_sg.wv)

    print("=== СРАВНЕНИЕ МОДЕЛЕЙ CBOW (dim=500, win=10) И SKIP-GRAM (dim=300, win=10) ===")
    print(f"CBOW:     словарь = {vocab_cbow} слов, время обучения = {cbow_time:.2f} с")
    print(f"Skip-gram: словарь = {vocab_sg} слов, время обучения = {sg_time:.2f} с\n")

    probe_pairs = [
        ("россия_NOUN", "государство_NOUN"),
        ("экономика_NOUN", "развитие_NOUN"),
        ("город_NOUN", "население_NOUN"),
    ]
    for w1, w2 in probe_pairs:
        if w1 in model_cbow.wv and w2 in model_cbow.wv:
            sim_cbow = model_cbow.wv.similarity(w1, w2)
            sim_sg = model_sg.wv.similarity(w1, w2)
            print(f"Сходство ({w1}, {w2}): CBOW = {sim_cbow:.4f} | Skip-gram = {sim_sg:.4f}")

    probe_words = ["россия_NOUN", "экономика_NOUN", "война_NOUN"]
    for word in probe_words:
        if word in model_cbow.wv and word in model_sg.wv:
            nn_cbow = [w for w, _ in model_cbow.wv.most_similar(word, topn=5)]
            nn_sg = [w for w, _ in model_sg.wv.most_similar(word, topn=5)]
            print(f"\nБлижайшие соседи для '{word}':")
            print(f"  CBOW:      {nn_cbow}")
            print(f"  Skip-gram: {nn_sg}")
    print()


# ==============================================================================
# 4. ЗАГРУЗКА МОДЕЛИ НКРЯ (180.zip) И ПОИСК СОСЕДЕЙ
# ==============================================================================
def load_rusvectores_model(zip_path: Path, extract_dir: Path) -> KeyedVectors:
    # Если уже распакованный файл модели лежит прямо в WORK_DIR или EXTRACTED_MODEL_DIR
    candidate_files: list[Path] = []
    for search_root in (extract_dir, WORK_DIR):
        if search_root.exists():
            for ext in ("*.bin", "*.bin.gz", "*.vec", "*.vec.gz", "*.txt"):
                candidate_files.extend(search_root.rglob(ext))

    # Отсеиваем наш сгенерированный файл предобработки
    candidate_files = [p for p in candidate_files if p.resolve() != PREPROCESSED_PATH.resolve()]

    if not candidate_files:
        if not zip_path.exists():
            raise FileNotFoundError(
                f"Не найден ни распакованный файл модели, ни архив {zip_path}. "
                f"Скачай http://vectors.nlpl.eu/repository/20/180.zip в {WORK_DIR}"
            )
        extract_dir.mkdir(parents=True, exist_ok=True)
        print(f"Распаковываю {zip_path} в {extract_dir}...")
        with zipfile.ZipFile(zip_path, "r") as zf:
            zf.extractall(extract_dir)

        for ext in ("*.bin", "*.bin.gz", "*.vec", "*.vec.gz", "*.txt"):
            candidate_files.extend(extract_dir.rglob(ext))

    if not candidate_files:
        raise FileNotFoundError(f"Внутри {zip_path} не найден файл модели (.bin / .vec / .txt).")

    # Предпочитаем model.bin / *.bin
    candidate_files.sort(key=lambda p: (0 if p.name == "model.bin" else 1 if p.suffix == ".bin" else 2, len(str(p))))
    model_file = candidate_files[0]
    print(f"Загружаю модель НКРЯ из: {model_file}")

    binary = model_file.suffix in {".bin", ".gz"} and not model_file.name.endswith(".vec.gz")
    if model_file.name.endswith(".vec.gz") or model_file.suffix == ".txt":
        binary = False

    return KeyedVectors.load_word2vec_format(str(model_file), binary=binary)


def query_nearest_neighbors(kv: KeyedVectors, words: list[str], topn: int = 10) -> None:
    print("=== БЛИЖАЙШИЕ СОСЕДИ В МОДЕЛИ НКРЯ (180) ===")
    for word in words:
        print(f"\nСлово: {word}")
        if word not in kv:
            print("  [Слово отсутствует в словаре модели]")
            continue
        for neighbor, score in kv.most_similar(word, topn=topn):
            print(f"  {neighbor:<22} косинусная близость: {score:.4f}")


def main() -> None:
    sentences = preprocess_corpus(INPUT_TEXT_PATH, PREPROCESSED_PATH)
    train_and_compare_models(sentences)
    kv_ncry = load_rusvectores_model(ZIP_MODEL_PATH, EXTRACTED_MODEL_DIR)
    query_nearest_neighbors(kv_ncry, TARGET_WORDS, topn=10)


if __name__ == "__main__":
    main()