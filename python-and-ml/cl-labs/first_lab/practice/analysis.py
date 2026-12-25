# analysis.py
from data import (
    CORPUS_SIZE, CHS_DATA, NKRYA_ABS,
    GRAMMAR_ABS, CHS_GRAMMAR
)

def compute_word_frequencies():
    """Расчёт относительных частот слов и отклонений от ЧС."""
    results = []
    for word, chs_freq in CHS_DATA.items():
        abs_freq = NKRYA_ABS[word]
        nkrya_freq = abs_freq / CORPUS_SIZE
        deviation = (nkrya_freq - chs_freq) / chs_freq * 100
        results.append({
            "word": word,
            "chs": chs_freq,
            "abs": abs_freq,
            "nkrya": nkrya_freq,
            "deviation": deviation,
        })
    return results

def compute_grammar_frequencies():
    """Расчёт относительных частот грамматических категорий."""
    results = []
    total = 0
    for cat, abs_freq in GRAMMAR_ABS.items():
        rel_freq = abs_freq / CORPUS_SIZE
        total += abs_freq
        chs = CHS_GRAMMAR.get(cat)
        results.append({
            "category": cat,
            "abs": abs_freq,
            "rel": rel_freq,
            "chs": chs,
            "diff": (rel_freq - chs) if chs else None,
        })
    return results, total

def analyze_word_deviations(results):
    """Формирование текстовых выводов по словам."""
    conclusions = []
    for r in results:
        dev = r["deviation"]
        if dev > 50:
            conclusions.append(
                f"Слово «{r['word']}» демонстрирует резкий рост "
                f"(+{dev:.0f}%) — характерная черта новостного жанра."
            )
        elif dev < -30:
            conclusions.append(
                f"Слово «{r['word']}» значительно теряет частоту "
                f"({dev:.0f}%) — объективность изложения."
            )
        elif abs(dev) <= 10:
            conclusions.append(
                f"Слово «{r['word']}» сохраняет частоту, близкую к ЧС "
                f"({dev:+.0f}%)."
            )
    return conclusions

def analyze_grammar_features(results):
    """Формирование текстовых выводов по грамматике."""
    conclusions = []
    for r in results:
        if r["chs"] is None:
            continue
        diff = r["diff"]
        if diff > 0.005:
            conclusions.append(
                f"Категория «{r['category']}» превышает норму ЧС "
                f"на {diff*100:.1f} п.п. — особенность новостного стиля."
            )
        elif diff < -0.005:
            conclusions.append(
                f"Категория «{r['category']}» ниже нормы ЧС "
                f"на {abs(diff)*100:.1f} п.п."
            )
    return conclusions