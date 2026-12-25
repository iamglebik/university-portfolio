# -*- coding: utf-8 -*-
r"""
Стратифицированная нарезка корпуса на n сегментов.
Каждый сегмент содержит пропорциональные доли всех источников
(Википедия, Gutenberg, Wikinews, Tatoeba).

Читает корпус из first_cda\practice\data\<lang>.txt,
пишет сегменты в second_cda\practice\segments\.
"""
import os
import sys
import json
import re

# вычисляем путь относительно этого файла, а не хардкодим диск
HERE = os.path.dirname(os.path.abspath(__file__))
FIRST_DIR = os.path.abspath(os.path.join(HERE, "..", "first_cda", "practice"))
sys.path.insert(0, FIRST_DIR)

from tokenizer import tokenize
from corpus_builder import DATA_DIR  # first_cda\practice\data

SEG_DIR = os.path.join(HERE, "segments")

_MARK_RE = re.compile(r"<<<(SOURCE|END):(\w+)>>>")


def _split_by_sources(text: str) -> dict[str, str]:
    """Делит корпус на блоки по маркерам <<<SOURCE:name>>>...<<<END:name>>>."""
    blocks: dict[str, list[str]] = {}
    pos = 0
    current = None
    for m in _MARK_RE.finditer(text):
        chunk = text[pos:m.start()]
        if current is not None:
            blocks.setdefault(current, []).append(chunk)
        kind, name = m.group(1), m.group(2)
        if kind == "SOURCE":
            current = name
        else:  # END
            current = None
        pos = m.end()
    # хвост
    if current is not None:
        blocks.setdefault(current, []).append(text[pos:])
    return {k: " ".join(v) for k, v in blocks.items()}


def _tokenize_block(block: str, lang: str) -> list[str]:
    if not block:
        return []
    toks = tokenize(block, lang=lang, remove_stopwords=False)
    return toks


def split_into_segments(lang: str, n: int = 4):
    corpus_path = os.path.join(DATA_DIR, f"{lang}.txt")
    if not os.path.exists(corpus_path):
        raise FileNotFoundError(f"Нет корпуса: {corpus_path}")

    with open(corpus_path, "r", encoding="utf-8") as f:
        text = f.read()

    # 1. разбить по источникам
    blocks = _split_by_sources(text)
    if not blocks:
        # старый корпус без маркеров — режем как раньше
        print(f"  [{lang}] маркеров источников нет, режу как единый текст")
        blocks = {"__all__": text}

    # 2. токенизировать каждый блок
    toks_per_src: dict[str, list[str]] = {}
    for name, block in blocks.items():
        toks = _tokenize_block(block, lang)
        toks_per_src[name] = toks
        print(f"  [{lang}] источник {name}: {len(toks):,} токенов")

    # 3. для каждого источника нарезать на n равных частей
    parts_per_src: dict[str, list[list[str]]] = {}
    for name, toks in toks_per_src.items():
        total = len(toks)
        bounds = [round(i * total / n) for i in range(n + 1)]
        parts_per_src[name] = [toks[bounds[k]:bounds[k + 1]] for k in range(n)]

    # 4. склеить сегмент i = конкатенация i-х частей всех источников
    os.makedirs(SEG_DIR, exist_ok=True)
    info = {"lang": lang, "n": n, "sources": list(toks_per_src.keys()),
            "segments": []}

    for i in range(n):
        seg_tokens: list[str] = []
        composition = {}
        for name, parts in parts_per_src.items():
            seg_tokens.extend(parts[i])
            composition[name] = len(parts[i])
        seg_path = os.path.join(SEG_DIR, f"{lang}_seg{i + 1}.txt")
        with open(seg_path, "w", encoding="utf-8") as f:
            f.write(" ".join(seg_tokens))
        info["segments"].append({
            "index": i + 1,
            "path": seg_path,
            "tokens": len(seg_tokens),
            "composition": composition,
        })
        print(f"  [{lang}] сегмент {i + 1}: {len(seg_tokens):,} токенов "
              f"({composition})")

    manifest = os.path.join(SEG_DIR, f"{lang}_info.json")
    with open(manifest, "w", encoding="utf-8") as f:
        json.dump(info, f, ensure_ascii=False, indent=2)
    print(f"  [{lang}] манифест -> {manifest}")
    return info


if __name__ == "__main__":
    for lang in ("ru", "en", "fr"):
        print(f"=== Нарезка {lang} ===")
        try:
            split_into_segments(lang, n=4)
        except Exception as e:
            print(f"  пропуск {lang}: {e}")