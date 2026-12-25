# -*- coding: utf-8 -*-
"""Задание 3. Коэффициент D Жуйана."""
import os
import sys
import csv
import json

FIRST_DIR = r"D:\Important\Labs\CL_labs\first_cda\practice"
sys.path.insert(0, FIRST_DIR)

import numpy as np
from tokenizer import tokenize

HERE = os.path.dirname(os.path.abspath(__file__))
SEG_DIR = os.path.join(HERE, "segments")
OUT = os.path.join(HERE, "out")


def load_segment_counts(lang: str, n: int = 4):
    counts = []
    for k in range(1, n + 1):
        path = os.path.join(SEG_DIR, f"{lang}_seg{k}.txt")
        if not os.path.exists(path):
            raise FileNotFoundError(f"Нет сегмента: {path}")
        with open(path, "r", encoding="utf-8") as f:
            text = f.read()
        tokens = tokenize(text, lang=lang, remove_stopwords=False)
        cnt = {}
        for t in tokens:
            cnt[t] = cnt.get(t, 0) + 1
        counts.append(cnt)
        print(f"  [{lang}] сегмент {k}: {len(tokens):,} токенов, "
              f"{len(cnt):,} уник. слов")
    return counts


def compute_jouyaux(lang: str, n: int = 4, top_n: int = 200):
    """
    D = 100 * (1 - sigma / (mu * sqrt(doc))),
    где doc — число сегментов, в которых встречается слово;
    mu и sigma считаются по этим doc сегментам.
    """
    seg_counts = load_segment_counts(lang, n)

    all_words = set()
    for c in seg_counts:
        all_words.update(c.keys())

    total_freq = {w: sum(c.get(w, 0) for c in seg_counts) for w in all_words}
    sorted_all = sorted(total_freq, key=lambda w: -total_freq[w])
    top_words = sorted_all[:top_n]
    rank_map = {w: i + 1 for i, w in enumerate(sorted_all)}

    rows = []
    for w in top_words:
        fi = np.array([c.get(w, 0) for c in seg_counts], dtype=float)
        nz = fi[fi > 0]
        doc = int(len(nz))

        if doc >= 2:
            mu = float(nz.mean())
            sigma = float(nz.std(ddof=0))
            d_coef = 100.0 * (1.0 - sigma / (mu * np.sqrt(doc)))
        elif doc == 1:
            mu = float(nz[0])
            sigma = 0.0
            d_coef = 100.0
        else:
            mu = 0.0
            sigma = 0.0
            d_coef = 0.0

        rows.append({
            "word": w, "mu": mu, "sigma": sigma,
            "rank": int(rank_map[w]), "D": d_coef, "doc": doc,
        })

    os.makedirs(OUT, exist_ok=True)
    csv_path = os.path.join(OUT, f"jouyaux_{lang}_top{top_n}.csv")
    with open(csv_path, "w", newline="", encoding="utf-8") as f:
        w = csv.writer(f, delimiter=";")
        w.writerow(["Слово", "Средняя частота (mu)", "СКО (sigma)",
                    "Ранг", "D", "Doc"])
        for r in rows:
            w.writerow([r["word"], f"{r['mu']:.2f}", f"{r['sigma']:.3f}",
                        r["rank"], f"{r['D']:.2f}", r["doc"]])

    Ds = [r["D"] for r in rows]
    return {
        "lang": lang, "n_segments": n, "top_n": top_n,
        "D_mean": float(np.mean(Ds)),
        "D_median": float(np.median(Ds)),
        "D_min": float(np.min(Ds)),
        "D_max": float(np.max(Ds)),
        "csv": csv_path,
    }


if __name__ == "__main__":
    results = []
    for lang in ("ru", "en", "fr"):
        print(f"=== Жуйан: {lang} ===")
        try:
            results.append(compute_jouyaux(lang, n=4, top_n=200))
        except Exception as e:
            print(f"  пропуск: {e}")

    os.makedirs(OUT, exist_ok=True)
    with open(os.path.join(OUT, "jouyaux_summary.json"), "w", encoding="utf-8") as f:
        json.dump(results, f, ensure_ascii=False, indent=2)

    print("\nИтог:")
    for r in results:
        print(f"  {r['lang']:>3}: D_mean={r['D_mean']:.1f}, "
              f"D_median={r['D_median']:.1f}, "
              f"диапазон [{r['D_min']:.1f}; {r['D_max']:.1f}]")