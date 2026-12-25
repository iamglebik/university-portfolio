# -*- coding: utf-8 -*-
"""Задание 2. Эмпирический закон Ципфа: длина слова ~ 1/частота."""
import os
import sys
import csv
import json

FIRST_DIR = r"D:\Important\Labs\CL_labs\first_cda\practice"
sys.path.insert(0, FIRST_DIR)

import numpy as np
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
from scipy.stats import pearsonr, spearmanr

from zipf import load_dict
from stopwords_service import SERVICE_WORDS

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "out")


def compute_empirical(lang: str, lemmatized: bool = True):
    tag = "lemma" if lemmatized else "raw"
    d = load_dict(lang, lemmatized)
    freq = d.data

    service = [w for w in SERVICE_WORDS.get(lang, []) if w in freq]
    if not service:
        raise ValueError(f"Ни одно служебное слово не найдено в словаре {lang}")

    rows = [{"word": w, "length": len(w), "freq": freq[w]} for w in service]
    lengths = np.array([r["length"] for r in rows], dtype=float)
    freqs = np.array([r["freq"] for r in rows], dtype=float)

    r_p, p_p = pearsonr(lengths, freqs)
    r_s, p_s = spearmanr(lengths, freqs)

    by_len = {}
    for r in rows:
        by_len.setdefault(r["length"], []).append(r["freq"])
    lengths_u = sorted(by_len)
    means = [float(np.mean(by_len[L])) for L in lengths_u]

    os.makedirs(OUT, exist_ok=True)

    fig, ax = plt.subplots(figsize=(7, 5))
    ax.scatter(lengths, freqs, alpha=0.7)
    ax.set_xlabel("Длина слова (символов)")
    ax.set_ylabel("Частота в корпусе")
    ax.set_title(f"Длина vs частота служебных слов — {lang} ({tag})")
    ax.grid(alpha=0.3)
    fig.tight_layout()
    png1 = os.path.join(OUT, f"zipf_emp_scatter_{lang}_{tag}.png")
    fig.savefig(png1, dpi=150)
    plt.close(fig)

    fig, ax = plt.subplots(figsize=(7, 5))
    ax.bar(lengths_u, means, color="steelblue")
    ax.set_xlabel("Длина слова")
    ax.set_ylabel("Средняя частота")
    ax.set_title(f"Средняя частота по длине — {lang} ({tag})")
    ax.grid(axis="y", alpha=0.3)
    fig.tight_layout()
    png2 = os.path.join(OUT, f"zipf_emp_bylen_{lang}_{tag}.png")
    fig.savefig(png2, dpi=150)
    plt.close(fig)

    csv_path = os.path.join(OUT, f"zipf_emp_{lang}_{tag}.csv")
    with open(csv_path, "w", newline="", encoding="utf-8") as f:
        w = csv.writer(f, delimiter=";")
        w.writerow(["word", "length", "freq"])
        for r in sorted(rows, key=lambda x: -x["freq"]):
            w.writerow([r["word"], r["length"], r["freq"]])

    return {
        "lang": lang, "dict": tag, "n_words": len(rows),
        "pearson_r": float(r_p), "pearson_p": float(p_p),
        "spearman_r": float(r_s), "spearman_p": float(p_s),
        "graph_scatter": png1, "graph_by_len": png2, "csv": csv_path,
    }


if __name__ == "__main__":
    results = []
    for lang in ("ru", "en", "fr"):
        for lem in (True, False):
            print(f"=== Эмпир. Ципф: {lang}, {'лемма' if lem else 'словоформа'} ===")
            try:
                results.append(compute_empirical(lang, lem))
            except Exception as e:
                print(f"  пропуск: {e}")

    os.makedirs(OUT, exist_ok=True)
    with open(os.path.join(OUT, "zipf_empirical_summary.json"), "w", encoding="utf-8") as f:
        json.dump(results, f, ensure_ascii=False, indent=2)

    print("\nИтог:")
    for r in results:
        print(f"  {r['lang']:>3} {r['dict']:>6}: "
              f"Pearson r={r['pearson_r']:.3f} (p={r['pearson_p']:.2g}), "
              f"Spearman r={r['spearman_r']:.3f}")