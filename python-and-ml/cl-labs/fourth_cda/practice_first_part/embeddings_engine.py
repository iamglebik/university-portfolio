import hashlib
import json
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

HERE = Path(__file__).resolve().parent
DATA_DIR = HERE / "data"

INPUT_TEXT_PATH = Path(r"D:\Important\Labs\CL_labs\first_cda\practice\data\ru.txt")
THEORY_DIR = Path(r"D:\Important\Labs\CL_labs\fourth_cda\theory")
PREPROCESSED_PATH = THEORY_DIR / "preprocessed_ru.txt"
ZIP_MODEL_PATH = THEORY_DIR / "180.zip"
EXTRACTED_MODEL_DIR = THEORY_DIR / "model_180"

SUMMARY_PATH = DATA_DIR / "rgr4_summary.json"
TOKENS_PATH = DATA_DIR / "rgr4_tokens.json"
PREP_INFO_PATH = DATA_DIR / "rgr4_prep_info.json"
CBOW_MODEL_PATH = DATA_DIR / "word2vec_cbow.model"
SG_MODEL_PATH = DATA_DIR / "word2vec_sg.model"
BUILD_META_PATH = DATA_DIR / "rgr4_build_meta.json"

DEFAULT_NCRY_WORDS = [
    "день_NOUN",
    "ночь_NOUN",
    "семантика_NOUN",
    "студент_NOUN",
    "студент_ADJ",
]

PROBE_PAIRS = [
    ("россия_NOUN", "государство_NOUN"),
    ("экономика_NOUN", "развитие_NOUN"),
    ("город_NOUN", "население_NOUN"),
]

PROBE_WORDS = ["россия_NOUN", "экономика_NOUN", "война_NOUN"]

_kv_cache: KeyedVectors | None = None
_morph_cache: dict[str, tuple[str, str] | None] = {}


def _ensure_stopwords() -> set[str]:
    try:
        return set(stopwords.words("russian"))
    except LookupError:
        nltk.download("stopwords", quiet=True)
        return set(stopwords.words("russian"))


def _map_pos_to_ud(pos: str | None) -> str:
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


def _file_signature(path: Path) -> dict:
    st = path.stat()
    return {
        "path": str(path.resolve()),
        "size": st.st_size,
        "mtime_ns": st.st_mtime_ns,
    }


def _is_prep_cache_valid() -> bool:
    if not INPUT_TEXT_PATH.exists() or not PREPROCESSED_PATH.exists() or not PREP_INFO_PATH.exists():
        return False
    try:
        info = json.loads(PREP_INFO_PATH.read_text(encoding="utf-8"))
        sig = _file_signature(INPUT_TEXT_PATH)
        return (
            info.get("source_size") == sig["size"]
            and info.get("source_mtime_ns") == sig["mtime_ns"]
            and info.get("total_tokens", 0) > 0
        )
    except Exception:
        return False


def _parse_token_cached(tok: str, morph: pymorphy3.MorphAnalyzer) -> tuple[str, str] | None:
    if tok in _morph_cache:
        return _morph_cache[tok]
    parsed = morph.parse(tok)
    if not parsed:
        _morph_cache[tok] = None
        return None
    best = parsed[0]
    res = (best.normal_form.lower(), _map_pos_to_ud(best.tag.POS))
    _morph_cache[tok] = res
    return res


def preprocess_text(force: bool = False) -> dict:
    if not force and _is_prep_cache_valid():
        return json.loads(PREP_INFO_PATH.read_text(encoding="utf-8"))

    if not INPUT_TEXT_PATH.exists():
        raise FileNotFoundError(f"Не найден исходный файл: {INPUT_TEXT_PATH}")

    DATA_DIR.mkdir(parents=True, exist_ok=True)
    THEORY_DIR.mkdir(parents=True, exist_ok=True)

    sig = _file_signature(INPUT_TEXT_PATH)
    stop_words = _ensure_stopwords()
    morph = pymorphy3.MorphAnalyzer()

    raw_text = INPUT_TEXT_PATH.read_text(encoding="utf-8", errors="ignore")
    lines = [line.strip() for line in raw_text.splitlines() if line.strip()]

    sentences: list[list[str]] = []
    processed_lines: list[str] = []
    unique_set: set[str] = set()
    total_tokens = 0

    for line in lines:
        tokens = re.findall(r"[А-Яа-яЁё]+(?:-[А-Яа-яЁё]+)*", line.lower())
        tagged_tokens: list[str] = []
        for tok in tokens:
            if tok in stop_words or len(tok) < 2:
                continue
            parsed_pair = _parse_token_cached(tok, morph)
            if not parsed_pair:
                continue
            lemma, ud_pos = parsed_pair
            if lemma in stop_words or len(lemma) < 2:
                continue
            tagged = f"{lemma}_{ud_pos}"
            tagged_tokens.append(tagged)
            unique_set.add(tagged)
            total_tokens += 1

        if tagged_tokens:
            sentences.append(tagged_tokens)
            processed_lines.append(" ".join(tagged_tokens))

    PREPROCESSED_PATH.write_text("\n".join(processed_lines), encoding="utf-8")

    flat_tokens = [t for s in sentences for t in s]
    TOKENS_PATH.write_text(json.dumps(flat_tokens, ensure_ascii=False), encoding="utf-8")

    info = {
        "source_file": str(INPUT_TEXT_PATH),
        "source_size": sig["size"],
        "source_mtime_ns": sig["mtime_ns"],
        "saved_file": str(PREPROCESSED_PATH),
        "raw_chars": len(raw_text),
        "sentences": len(sentences),
        "total_tokens": total_tokens,
        "unique_tokens": len(unique_set),
        "preview": " ".join(flat_tokens[:60]),
    }
    PREP_INFO_PATH.write_text(json.dumps(info, ensure_ascii=False, indent=2), encoding="utf-8")
    return info


def _load_sentences_from_preprocessed() -> list[list[str]]:
    if not PREPROCESSED_PATH.exists():
        preprocess_text(force=False)
    lines = PREPROCESSED_PATH.read_text(encoding="utf-8").splitlines()
    return [line.split() for line in lines if line.strip()]


def _corpus_fingerprint(prep_info: dict) -> str:
    payload = json.dumps(
        {
            "source_size": prep_info.get("source_size"),
            "source_mtime_ns": prep_info.get("source_mtime_ns"),
            "total_tokens": prep_info.get("total_tokens"),
            "cbow": {"vector_size": 500, "window": 10, "min_count": 2, "sg": 0, "epochs": 10},
            "sg": {"vector_size": 300, "window": 10, "min_count": 2, "sg": 1, "epochs": 10},
        },
        sort_keys=True,
    )
    return hashlib.sha256(payload.encode("utf-8")).hexdigest()


def _load_kv_file(model_file: Path) -> KeyedVectors:
    binary = model_file.suffix in {".bin", ".gz"} and not model_file.name.endswith(".vec.gz")
    if model_file.name.endswith(".vec.gz") or model_file.suffix == ".txt":
        binary = False
    try:
        return KeyedVectors.load_word2vec_format(str(model_file), binary=binary, mmap="r")
    except TypeError:
        return KeyedVectors.load_word2vec_format(str(model_file), binary=binary)


def load_ncry_kv() -> KeyedVectors:
    global _kv_cache
    if _kv_cache is not None:
        return _kv_cache

    candidate_files: list[Path] = []
    for root in (EXTRACTED_MODEL_DIR, THEORY_DIR):
        if root.exists():
            for ext in ("*.bin", "*.bin.gz", "*.vec", "*.vec.gz", "*.txt"):
                candidate_files.extend(root.rglob(ext))

    candidate_files = [
        p for p in candidate_files if p.resolve() != PREPROCESSED_PATH.resolve()
    ]

    if not candidate_files:
        if not ZIP_MODEL_PATH.exists():
            raise FileNotFoundError(
                f"Не найден архив модели {ZIP_MODEL_PATH}. "
                f"Скачай http://vectors.nlpl.eu/repository/20/180.zip"
            )
        EXTRACTED_MODEL_DIR.mkdir(parents=True, exist_ok=True)
        with zipfile.ZipFile(ZIP_MODEL_PATH, "r") as zf:
            zf.extractall(EXTRACTED_MODEL_DIR)
        for ext in ("*.bin", "*.bin.gz", "*.vec", "*.vec.gz", "*.txt"):
            candidate_files.extend(EXTRACTED_MODEL_DIR.rglob(ext))

    if not candidate_files:
        raise FileNotFoundError(f"Внутри {ZIP_MODEL_PATH} не найден файл модели.")

    candidate_files.sort(
        key=lambda p: (
            0 if p.name == "model.bin" else 1 if p.suffix == ".bin" else 2,
            len(str(p)),
        )
    )
    _kv_cache = _load_kv_file(candidate_files[0])
    return _kv_cache


def query_ncry_word(word: str, topn: int = 10) -> dict:
    kv = load_ncry_kv()
    w = word.strip()
    if w not in kv:
        return {"word": w, "found": False, "neighbors": []}
    neighbors = [
        {"word": nb, "similarity": round(float(score), 4)}
        for nb, score in kv.most_similar(w, topn=topn)
    ]
    return {"word": w, "found": True, "neighbors": neighbors}


def _evaluate_w2v(model_cbow: Word2Vec, model_sg: Word2Vec, cbow_time: float, sg_time: float, prep_info: dict) -> dict:
    kv = load_ncry_kv()

    pairs_comparison = []
    for w1, w2 in PROBE_PAIRS:
        if w1 in model_cbow.wv and w2 in model_cbow.wv:
            sim_c = round(float(model_cbow.wv.similarity(w1, w2)), 4)
            sim_s = round(float(model_sg.wv.similarity(w1, w2)), 4)
            pairs_comparison.append({
                "w1": w1,
                "w2": w2,
                "cbow": sim_c,
                "skipgram": sim_s,
                "delta": round(sim_s - sim_c, 4),
            })

    words_comparison = []
    for w in PROBE_WORDS:
        if w in model_cbow.wv and w in model_sg.wv:
            nn_c = [
                {"word": nb, "similarity": round(float(sc), 4)}
                for nb, sc in model_cbow.wv.most_similar(w, topn=5)
            ]
            nn_s = [
                {"word": nb, "similarity": round(float(sc), 4)}
                for nb, sc in model_sg.wv.most_similar(w, topn=5)
            ]
            words_comparison.append({
                "word": w,
                "cbow": nn_c,
                "skipgram": nn_s,
            })

    ncry_results = [query_ncry_word(w, topn=10) for w in DEFAULT_NCRY_WORDS]

    return {
        "gensim_version": gensim.__version__,
        "prep": prep_info,
        "task1": {
            "cbow": {
                "algorithm": "CBOW (sg=0)",
                "vector_size": 500,
                "window": 10,
                "min_count": 2,
                "vocab_size": len(model_cbow.wv),
                "train_time_sec": cbow_time,
            },
            "skipgram": {
                "algorithm": "Skip-gram (sg=1)",
                "vector_size": 300,
                "window": 10,
                "min_count": 2,
                "vocab_size": len(model_sg.wv),
                "train_time_sec": sg_time,
            },
            "pairs_comparison": pairs_comparison,
            "words_comparison": words_comparison,
        },
        "task2": {
            "model_id": "180 (НКРЯ, RusVectōrēs)",
            "vocab_size": len(kv),
            "vector_size": kv.vector_size,
            "targets": ncry_results,
        },
    }


def build_all(force_retrain: bool = False) -> dict:
    assert tuple(int(x) for x in gensim.__version__.split(".")[:2]) >= (3, 7), (
        f"Требуется gensim >= 3.7.0, текущая версия: {gensim.__version__}"
    )

    DATA_DIR.mkdir(parents=True, exist_ok=True)
    prep_info = preprocess_text(force=force_retrain)
    fingerprint = _corpus_fingerprint(prep_info)

    can_reuse_models = (
        not force_retrain
        and CBOW_MODEL_PATH.exists()
        and SG_MODEL_PATH.exists()
        and BUILD_META_PATH.exists()
    )

    if can_reuse_models:
        try:
            meta = json.loads(BUILD_META_PATH.read_text(encoding="utf-8"))
            if meta.get("fingerprint") == fingerprint:
                model_cbow = Word2Vec.load(str(CBOW_MODEL_PATH))
                model_sg = Word2Vec.load(str(SG_MODEL_PATH))
                summary = _evaluate_w2v(
                    model_cbow,
                    model_sg,
                    cbow_time=float(meta.get("cbow_time_sec", 0.0)),
                    sg_time=float(meta.get("sg_time_sec", 0.0)),
                    prep_info=prep_info,
                )
                SUMMARY_PATH.write_text(
                    json.dumps(summary, ensure_ascii=False, indent=2), encoding="utf-8"
                )
                return summary
        except Exception:
            pass

    sentences = _load_sentences_from_preprocessed()
    workers = os.cpu_count() or 4

    t0 = time.perf_counter()
    model_cbow = Word2Vec(
        sentences=sentences,
        vector_size=500,
        window=10,
        min_count=2,
        sg=0,
        workers=workers,
        epochs=10,
        seed=42,
    )
    cbow_time = round(time.perf_counter() - t0, 2)

    t0 = time.perf_counter()
    model_sg = Word2Vec(
        sentences=sentences,
        vector_size=300,
        window=10,
        min_count=2,
        sg=1,
        workers=workers,
        epochs=10,
        seed=42,
    )
    sg_time = round(time.perf_counter() - t0, 2)

    model_cbow.save(str(CBOW_MODEL_PATH))
    model_sg.save(str(SG_MODEL_PATH))
    BUILD_META_PATH.write_text(
        json.dumps(
            {
                "fingerprint": fingerprint,
                "cbow_time_sec": cbow_time,
                "sg_time_sec": sg_time,
            },
            ensure_ascii=False,
            indent=2,
        ),
        encoding="utf-8",
    )

    summary = _evaluate_w2v(model_cbow, model_sg, cbow_time, sg_time, prep_info)
    SUMMARY_PATH.write_text(
        json.dumps(summary, ensure_ascii=False, indent=2), encoding="utf-8"
    )
    return summary


def load_summary() -> dict | None:
    if not SUMMARY_PATH.exists():
        return None
    return json.loads(SUMMARY_PATH.read_text(encoding="utf-8"))


def load_prep_info() -> dict | None:
    if not PREP_INFO_PATH.exists():
        return None
    return json.loads(PREP_INFO_PATH.read_text(encoding="utf-8"))


def load_tokens(limit: int = 200) -> dict:
    if not TOKENS_PATH.exists():
        preprocess_text(force=False)
    tokens = json.loads(TOKENS_PATH.read_text(encoding="utf-8"))
    return {
        "total": len(tokens),
        "unique": len(set(tokens)),
        "items": tokens[:limit],
    }