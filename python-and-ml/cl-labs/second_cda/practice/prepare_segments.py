# -*- coding: utf-8 -*-
r"""
Нарезка корпуса на n примерно равных сегментов ПО ТОКЕНАМ.
Читает корпус из first_cda\practice\data\<lang>.txt,
пишет сегменты в second_cda\practice\segments\.
"""
import os
import sys
import json
import re

FIRST_DIR = r"D:\Important\Labs\CL_labs\first_cda\practice"
sys.path.insert(0, FIRST_DIR)

from tokenizer import tokenize
from corpus_builder import DATA_DIR  # first_cda\practice\data

HERE = os.path.dirname(os.path.abspath(__file__))
SEG_DIR = os.path.join(HERE, "segments")


def clean_wiki(text: str) -> str:
    text = re.sub(r"\{\{[^{}]*\}\}", " ", text)
    text = re.sub(r"\[\[(?:[^\]|]*\|)?([^\]]*)\]\]", r"\1", text)
    text = re.sub(r"==+[^=]+==+", " ", text)
    text = re.sub(r"https?://\S+", " ", text)
    text = re.sub(r"<[^>]+>", " ", text)
    return text


def split_into_segments(lang: str, n: int = 4, clean: bool = True):
    corpus_path = os.path.join(DATA_DIR, f"{lang}.txt")
    if not os.path.exists(corpus_path):
        raise FileNotFoundError(f"Нет корпуса: {corpus_path}")

    with open(corpus_path, "r", encoding="utf-8") as f:
        text = f.read()
    if clean:
        text = clean_wiki(text)

    tokens = tokenize(text, lang=lang, remove_stopwords=False)
    total = len(tokens)
    if total == 0:
        raise ValueError("Пустой корпус после токенизации")

    os.makedirs(SEG_DIR, exist_ok=True)
    bounds = [round(i * total / n) for i in range(n + 1)]
    info = {"lang": lang, "n": n, "total_tokens": total, "segments": []}

    for k in range(n):
        a, b = bounds[k], bounds[k + 1]
        seg_tokens = tokens[a:b]
        seg_path = os.path.join(SEG_DIR, f"{lang}_seg{k + 1}.txt")
        with open(seg_path, "w", encoding="utf-8") as f:
            f.write(" ".join(seg_tokens))
        info["segments"].append({"index": k + 1, "path": seg_path,
                                 "tokens": len(seg_tokens)})
        print(f"  [{lang}] сегмент {k + 1}: {len(seg_tokens):,} токенов -> {seg_path}")

    manifest = os.path.join(SEG_DIR, f"{lang}_info.json")
    with open(manifest, "w", encoding="utf-8") as f:
        json.dump(info, f, ensure_ascii=False, indent=2)
    print(f"  [{lang}] манифест -> {manifest}")
    return info


if __name__ == "__main__":
    for lang in ("ru", "en", "fr"):
        print(f"=== Нарезка {lang} ===")
        try:
            split_into_segments(lang, n=4, clean=True)
        except Exception as e:
            print(f"  пропуск {lang}: {e}")