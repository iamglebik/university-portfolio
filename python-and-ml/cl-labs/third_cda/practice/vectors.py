# vectors.py
"""
Векторные модели текстов РГР3:
  - one-hot + пересечение мультимножеств
  - TF + косинус
  - Bag-of-words для 2-грамм + косинус
  - TF-IDF + косинус
  - TF-IDF со стеммингом (только en)
  - показательные примеры (examples.json)
"""
import os, sys, json, math
from collections import Counter

HERE = os.path.dirname(os.path.abspath(__file__))
FIRST_DIR = os.path.abspath(os.path.join(HERE, "..", "..", "first_cda", "practice"))
if not os.path.isdir(FIRST_DIR):
    FIRST_DIR = r"D:\Important\Labs\CL_labs\first_cda\practice"
sys.path.insert(0, FIRST_DIR)

from tokenizer import tokenize, tokenize_and_lemmatize

TEXTS = os.path.join(HERE, "texts")
DATA  = os.path.join(HERE, "data")
os.makedirs(DATA, exist_ok=True)

LANGS = ("ru", "en")


# ============================================================
# Дополнительная очистка поверх пайплайна РГР1
# ============================================================

import pymorphy3
_morph = pymorphy3.MorphAnalyzer()

EXTRA_STOP_RU = {
    "её", "ее", "вместе", "также", "свой", "своя", "своё", "свои",
    "своего", "своей", "своих", "согласно", "который", "которая",
    "которое", "которые", "которых", "котором", "год", "года",
    "году", "годов", "годы", "свыше", "среди", "себя", "собой",
}

EXTRA_STOP_EN = {
    "as", "time", "also", "would", "could", "should", "may", "might",
    "must", "shall", "use", "used", "using", "make", "made",
    "go", "went", "gone", "come", "came", "get", "got",
    "give", "gave", "take", "took", "taken",
    "say", "said", "see", "saw", "seen",
    "know", "knew", "known", "think", "thought",
}

JUNK = {
    "км", "см", "мм", "мг", "кг", "кв", "тыс", "млн", "млрд", "рф",
    "rd", "th", "st", "nd", "yr", "vs", "etc",
}


def _extra_clean(toks, lang):
    """Дополнительная чистка: .lower() для RU + расширенные стоп-слова + мусор."""
    if lang == "ru":
        fixed = []
        for t in toks:
            try:
                fixed.append(_morph.parse(t.lower())[0].normal_form)
            except Exception:
                fixed.append(t.lower())
        toks = fixed
        toks = [t for t in toks if t not in EXTRA_STOP_RU]
    elif lang == "en":
        toks = [t for t in toks if t not in EXTRA_STOP_EN]
    toks = [t for t in toks if t not in JUNK]
    return toks


# ---------- нормализация ----------

def load_tokens(lang, n, mode="lemma"):
    path = os.path.join(TEXTS, f"{lang}_text{n}.txt")
    if not os.path.exists(path):
        raise FileNotFoundError(f"Нет {path} — запусти text_picker.py")
    text = open(path, encoding="utf-8").read()

    if mode == "lemma":
        toks = tokenize_and_lemmatize(text, lang, remove_stopwords=True)
    elif mode == "raw":
        toks = tokenize(text, lang=lang, remove_stopwords=True)
    elif mode == "stem":
        if lang != "en":
            raise ValueError("стемминг — только для en")
        from nltk.stem import SnowballStemmer
        stemmer = SnowballStemmer("english")
        toks = tokenize(text, lang="en", remove_stopwords=True)
        toks = [stemmer.stem(w) for w in toks]
    else:
        raise ValueError(f"unknown mode: {mode}")

    return _extra_clean(toks, lang)


def balanced_pair(lang, mode="lemma"):
    """Возвращает пару текстов, обрезанных до равного числа токенов."""
    t1 = load_tokens(lang, 1, mode)
    t2 = load_tokens(lang, 2, mode)
    n = min(len(t1), len(t2))
    return t1[:n], t2[:n]


# ---------- примитивы ----------

def vocab_of(*token_lists):
    vocab = set()
    for t in token_lists:
        vocab.update(t)
    return sorted(vocab)


def one_hot(tokens, vocab):
    s = set(tokens)
    return [1 if w in s else 0 for w in vocab]


def tf_vector(tokens, vocab):
    c = Counter(tokens)
    n = len(tokens) or 1
    return [c[w] / n for w in vocab]


def cosine(v1, v2):
    dot = sum(a * b for a, b in zip(v1, v2))
    n1 = math.sqrt(sum(a * a for a in v1))
    n2 = math.sqrt(sum(b * b for b in v2))
    return dot / (n1 * n2) if n1 and n2 else 0.0


def multiset_intersection(c1, c2):
    return sum(min(c1[w], c2[w]) for w in (c1.keys() | c2.keys()))


def bigrams(tokens):
    return [f"{tokens[i]} {tokens[i+1]}" for i in range(len(tokens) - 1)]


def tfidf_pair(t1, t2, vocab):
    """Возвращает (v1, v2) для N=2 со сглаживанием."""
    c1, c2 = Counter(t1), Counter(t2)
    n1, n2 = len(t1) or 1, len(t2) or 1
    N = 2
    df = {w: (1 if c1[w] else 0) + (1 if c2[w] else 0) for w in vocab}
    idf = {w: math.log(N / (df[w] + 1)) + 1 for w in vocab}
    v1 = [(c1[w] / n1) * idf[w] for w in vocab]
    v2 = [(c2[w] / n2) * idf[w] for w in vocab]
    return v1, v2


# ---------- задания ----------

def task1(lang, mode="lemma"):
    t1, t2 = balanced_pair(lang, mode)
    vocab = vocab_of(t1, t2)

    c1, c2 = Counter(t1), Counter(t2)
    inter = multiset_intersection(c1, c2)
    total1 = sum(c1.values())
    total2 = sum(c2.values())
    union = total1 + total2 - inter

    oh1, oh2 = one_hot(t1, vocab), one_hot(t2, vocab)
    tf1, tf2 = tf_vector(t1, vocab), tf_vector(t2, vocab)

    return {
        "mode": mode,
        "tokens1": len(t1), "tokens2": len(t2),
        "unique1": len(c1), "unique2": len(c2),
        "vocab": len(vocab),
        "multiset1": total1, "multiset2": total2,
        "intersection_multiset": inter,
        "jaccard_multiset": round(inter / union, 4) if union else 0.0,
        "onehot_cosine": round(cosine(oh1, oh2), 4),
        "tf_cosine": round(cosine(tf1, tf2), 4),
    }


def task2(lang, mode="lemma"):
    t1, t2 = balanced_pair(lang, mode)
    b1, b2 = bigrams(t1), bigrams(t2)
    vocab = vocab_of(b1, b2)
    v1, v2 = tf_vector(b1, vocab), tf_vector(b2, vocab)
    return {
        "mode": mode,
        "bigrams1": len(b1), "bigrams2": len(b2),
        "vocab_bigrams": len(vocab),
        "tf_cosine": round(cosine(v1, v2), 4),
    }


def task3(lang, mode="lemma"):
    t1, t2 = balanced_pair(lang, mode)
    vocab = vocab_of(t1, t2)
    v1, v2 = tfidf_pair(t1, t2, vocab)
    return {
        "mode": mode,
        "vocab": len(vocab),
        "tfidf_cosine": round(cosine(v1, v2), 4),
    }


def build_lang(lang):
    result = {
        "lang": lang,
        "task1": task1(lang, "lemma"),
        "task2": task2(lang, "lemma"),
        "task3": task3(lang, "lemma"),
    }
    if lang == "en":
        result["task4"] = {
            "tfidf_lemma": result["task3"]["tfidf_cosine"],
            "tfidf_stem":  task3("en", "stem")["tfidf_cosine"],
            "stem_vocab":  task3("en", "stem")["vocab"],
            "lemma_vocab": result["task3"]["vocab"],
        }
    return result


def save(lang, data):
    path = os.path.join(DATA, f"{lang}_models.json")
    with open(path, "w", encoding="utf-8") as f:
        json.dump(data, f, ensure_ascii=False, indent=2)


def build_all():
    out = {"langs": {}}
    for lang in LANGS:
        d = build_lang(lang)
        save(lang, d)
        out["langs"][lang] = d
    with open(os.path.join(DATA, "summary.json"), "w", encoding="utf-8") as f:
        json.dump(out, f, ensure_ascii=False, indent=2)
    return out


# ============================================================
# Показательные примеры (для отчёта / UI)
# ============================================================

def _top_common(t1, t2, k=20):
    """Топ-k слов, общих для T1 и T2, по min(c1, c2)."""
    c1, c2 = Counter(t1), Counter(t2)
    common = []
    for w in (c1.keys() & c2.keys()):
        common.append((w, c1[w], c2[w], min(c1[w], c2[w])))
    common.sort(key=lambda x: (-x[3], x[0]))
    return [
        {"word": w, "t1": a, "t2": b, "min": m}
        for w, a, b, m in common[:k]
    ]


def _top_only(t, other, k=10):
    """Топ-k слов, которые есть только в t (нет в other)."""
    c = Counter(t)
    other_set = set(other)
    only = [(w, n) for w, n in c.items() if w not in other_set]
    only.sort(key=lambda x: (-x[1], x[0]))
    return [{"word": w, "count": n} for w, n in only[:k]]


def _top_common_bigrams(t1, t2, k=10):
    """Топ-k общих биграмм."""
    bg1, bg2 = bigrams(t1), bigrams(t2)
    c1, c2 = Counter(bg1), Counter(bg2)
    common = []
    for w in (c1.keys() & c2.keys()):
        common.append((w, c1[w], c2[w]))
    common.sort(key=lambda x: (-min(x[1], x[2]), x[0]))
    return [
        {"bigram": w, "t1": a, "t2": b, "min": min(a, b)}
        for w, a, b in common[:k]
    ]


def _example_multiset(t1, t2, words):
    """Для заданных слов — c1, c2, min. Плюс сумма min по этим словам."""
    c1, c2 = Counter(t1), Counter(t2)
    rows = []
    total_min = 0
    for w in words:
        a, b = c1[w], c2[w]
        m = min(a, b)
        total_min += m
        rows.append({"word": w, "t1": a, "t2": b, "min": m})
    return rows, total_min


def _example_onehot_vs_tf(t1, t2, words):
    """Для заданных слов — one-hot и TF в каждом тексте."""
    c1, c2 = Counter(t1), Counter(t2)
    n1, n2 = len(t1) or 1, len(t2) or 1
    rows = []
    for w in words:
        rows.append({
            "word": w,
            "oh1": 1 if c1[w] else 0, "oh2": 1 if c2[w] else 0,
            "tf1": round(c1[w] / n1, 6),
            "tf2": round(c2[w] / n2, 6),
        })
    return rows


def _stem_examples(lang, n, k=12):
    """Примеры: словоформа → lemma → stem (только для en)."""
    if lang != "en":
        return []
    from nltk.stem import SnowballStemmer
    stemmer = SnowballStemmer("english")

    path = os.path.join(TEXTS, f"{lang}_text{n}.txt")
    text = open(path, encoding="utf-8").read()

    raw = tokenize(text, lang=lang, remove_stopwords=True)
    lemma = tokenize_and_lemmatize(text, lang=lang, remove_stopwords=True)

    pairs = []
    seen = set()
    for r, l in zip(raw, lemma):
        key = (r, l)
        if key in seen:
            continue
        seen.add(key)
        s = stemmer.stem(r)
        if r != l or r != s:
            pairs.append({"form": r, "lemma": l, "stem": s})
        if len(pairs) >= k:
            break
    return pairs


def build_examples():
    """Собирает показательные примеры для RU и EN, пишет data/examples.json."""
    out = {"langs": {}}

    for lang in LANGS:
        mode = "lemma"
        t1, t2 = balanced_pair(lang, mode)

        common = _top_common(t1, t2, k=20)
        sample_words = [r["word"] for r in common[:5]]

        ms_rows, ms_total = _example_multiset(t1, t2, sample_words)
        oh_tf_rows = _example_onehot_vs_tf(t1, t2, sample_words)

        out["langs"][lang] = {
            "tokens1": len(t1),
            "tokens2": len(t2),
            "top_common_words": common,
            "top_only_in_t1": _top_only(t1, t2, k=10),
            "top_only_in_t2": _top_only(t2, t1, k=10),
            "top_common_bigrams": _top_common_bigrams(t1, t2, k=10),
            "multiset_example": {
                "words": sample_words,
                "rows": ms_rows,
                "sum_min": ms_total,
            },
            "onehot_vs_tf_example": oh_tf_rows,
        }

        if lang == "en":
            out["langs"][lang]["stem_examples"] = _stem_examples("en", 1, k=12)

    path = os.path.join(DATA, "examples.json")
    with open(path, "w", encoding="utf-8") as f:
        json.dump(out, f, ensure_ascii=False, indent=2)
    return out


def print_examples(lang):
    """Печатает примеры в консоль (для отчёта)."""
    t1, t2 = balanced_pair(lang, "lemma")
    common = _top_common(t1, t2, k=10)
    print(f"\n=== {lang.upper()}: топ-10 общих слов ===")
    print(f"{'слово':<20}{'T1':>8}{'T2':>8}{'min':>8}")
    for r in common:
        print(f"{r['word']:<20}{r['t1']:>8}{r['t2']:>8}{r['min']:>8}")

    bgs = _top_common_bigrams(t1, t2, k=10)
    print(f"\n=== {lang.upper()}: топ-10 общих биграмм ===")
    print(f"{'биграмма':<30}{'T1':>8}{'T2':>8}{'min':>8}")
    for r in bgs:
        print(f"{r['bigram']:<30}{r['t1']:>8}{r['t2']:>8}{r['min']:>8}")


if __name__ == "__main__":
    data = build_all()
    examples = build_examples()

    print(json.dumps(data, ensure_ascii=False, indent=2))

    for lang in LANGS:
        print_examples(lang)

    if "en" in examples["langs"]:
        print("\n=== EN: примеры нормализации ===")
        print(f"{'словоформа':<20}{'lemma':<20}{'stem':<20}")
        for r in examples["langs"]["en"].get("stem_examples", []):
            print(f"{r['form']:<20}{r['lemma']:<20}{r['stem']:<20}")

    print("\nСохранено: data/summary.json, data/<lang>_models.json, data/examples.json")