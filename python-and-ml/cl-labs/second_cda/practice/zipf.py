# -*- coding: utf-8 -*-
"""Задание 1. Закон Ципфа: f * r = c."""
import os
import sys
import csv
import json
import math

FIRST_DIR = r"D:\Important\Labs\CL_labs\first_cda\practice"
sys.path.insert(0, FIRST_DIR)

import numpy as np
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt

from dictionary import FrequencyDictionary
from corpus_builder import DATA_DIR

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "out")


def load_dict(lang: str, lemmatized: bool) -> FrequencyDictionary:
    suffix = "_dict.json" if lemmatized else "_dict_raw.json"
    path = os.path.join(DATA_DIR, f"{lang}{suffix}")
    return FrequencyDictionary(lang, path)


def compute_zipf(lang: str, lemmatized: bool, top_n: int = 1000):
    tag = "lemma" if lemmatized else "raw"
    d = load_dict(lang, lemmatized)
    items = d.sorted_by_freq(reverse=True)

    ranks = np.arange(1, len(items) + 1, dtype=float)
    freqs = np.array([c for _, c in items], dtype=float)
    fr = freqs * ranks
    c_mean = float(np.mean(fr))

    mask = (ranks >= 10) & (ranks <= 10000) & (freqs > 0)
    lr = np.log10(ranks[mask])
    lf = np.log10(freqs[mask])
    b, a = np.polyfit(lr, lf, 1)
    alpha = -b
    c_reg = float(10 ** a)

    lo, hi = 100, min(5000, len(items))
    c_mid = float(np.median(fr[lo:hi])) if hi > lo else c_mean

    os.makedirs(OUT, exist_ok=True)
    fig, ax = plt.subplots(figsize=(7, 5))
    ax.loglog(ranks, freqs, lw=1.0, label="f(r) эмпирическая")
    rr = np.logspace(0, math.log10(len(items)), 200)
    ax.loglog(rr, c_mid / rr, "--", lw=1.2, label=f"f = c/r, c={c_mid:.0f}")
    ax.set_xlabel("Ранг r")
    ax.set_ylabel("Частота f")
    ax.set_title(f"Закон Ципфа — {lang} ({tag})")
    ax.grid(True, which="both", alpha=0.3)
    ax.legend()
    fig.tight_layout()
    png = os.path.join(OUT, f"zipf_{lang}_{tag}.png")
    fig.savefig(png, dpi=150)
    plt.close(fig)

    csv_path = os.path.join(OUT, f"zipf_{lang}_{tag}_top{top_n}.csv")
    with open(csv_path, "w", newline="", encoding="utf-8") as f:
        w = csv.writer(f, delimiter=";")
        w.writerow(["rank", "word", "freq", "f*r"])
        for i in range(min(top_n, len(items))):
            word, freq = items[i]
            w.writerow([i + 1, word, freq, float(freq) * (i + 1)])

    return {
        "lang": lang, "dict": tag,
        "unique_words": len(items),
        "total_tokens": int(freqs.sum()),
        "c_mean": c_mean, "c_median_mid": c_mid,
        "c_regression": c_reg, "alpha_regression": float(alpha),
        "graph": png, "csv_top": csv_path,
    }


if __name__ == "__main__":
    results = []
    for lang in ("ru", "en", "fr"):
        for lem in (True, False):
            print(f"=== Ципф: {lang}, {'лемма' if lem else 'словоформа'} ===")
            try:
                results.append(compute_zipf(lang, lem))
            except Exception as e:
                print(f"  пропуск: {e}")

    os.makedirs(OUT, exist_ok=True)
    with open(os.path.join(OUT, "zipf_summary.json"), "w", encoding="utf-8") as f:
        json.dump(results, f, ensure_ascii=False, indent=2)

    print("\nИтог:")
    for r in results:
        print(f"  {r['lang']:>3} {r['dict']:>6}: "
              f"c_mean={r['c_mean']:.1f}, c_mid={r['c_median_mid']:.1f}, "
              f"c_reg={r['c_regression']:.1f}, alpha={r['alpha_regression']:.3f}")