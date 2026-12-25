# main.py
# -*- coding: utf-8 -*-
"""Лабораторная работа №1. Вариант 21: Синяков Глеб. Красная цветовая схема."""

from analysis import (
    compute_word_frequencies, compute_grammar_frequencies,
    analyze_word_deviations, analyze_grammar_features,
)
from data import CORPUS_SIZE

HTML_TEMPLATE = """<!DOCTYPE html>
<html lang="ru">
<head>
<meta charset="UTF-8">
<title>Лабораторная работа №1 — Вариант 21</title>
<style>
    body {{
        font-family: 'Segoe UI', Arial, sans-serif;
        margin: 40px;
        background: #fff5f5;          /* светло-красный фон */
        color: #2b0000;
    }}
    h1, h2, h3 {{ color: #b30000; }}  /* красные заголовки */

    .card {{
        background: #ffffff;
        border: 1px solid #ffcccc;
        border-left: 6px solid #b30000;   /* красная полоса слева */
        border-radius: 10px;
        padding: 25px 30px;
        margin-bottom: 25px;
        box-shadow: 0 2px 10px rgba(179, 0, 0, 0.12);
    }}

    table {{
        border-collapse: collapse;
        width: 100%;
        margin-top: 15px;
    }}
    th, td {{
        border: 1px solid #e06666;        /* красноватые границы */
        padding: 8px 12px;
        text-align: center;
    }}
    th {{
        background: #b30000;              /* красная шапка */
        color: #ffffff;
    }}
    tr:nth-child(even) {{ background: #ffe5e5; }}   /* чередование красного */

    .pos {{ color: #b30000; font-weight: bold; }}   /* рост — красный */
    .neg {{ color: #7a0000; font-weight: bold; }}   /* падение — тёмно-красный */

    .conclusion {{
        background: #ffe5e5;
        border-left: 4px solid #b30000;
        padding: 10px 15px;
        margin: 8px 0;
        border-radius: 4px;
        color: #4d0000;
    }}

    .total-row {{
        background: #ffcccc !important;
        font-weight: bold;
        color: #7a0000;
    }}

    .footer {{
        text-align: center;
        color: #b30000;
        font-size: 0.9em;
        margin-top: 40px;
    }}
</style>
</head>
<body>

<div class="card">
    <h1>Лабораторная работа №1</h1>
    <p><b>Тема:</b> Анализ частот слов и грамматических категорий
       в Национальном корпусе русского языка</p>
    <p><b>Вариант:</b> 21 — Синяков Глеб Максимович</p>
    <p><b>Тематика подкорпуса:</b> новости</p>
    <p><b>Объём подкорпуса:</b> {corpus_size:,} словоупотреблений</p>
</div>

<div class="card">
    <h2>Часть 1. Частота слов в подкорпусе «Новости»</h2>
    <table>
        <tr>
            <th>Слово</th>
            <th>Частотность (ЧС)</th>
            <th>Абсолют. частота (НКРЯ)</th>
            <th>Частотность (НКРЯ)</th>
            <th>Отклонение</th>
        </tr>
        {word_rows}
    </table>
</div>

<div class="card">
    <h2>Выводы по распределению слов</h2>
    {word_conclusions}
</div>

<div class="card">
    <h2>Часть 2. Грамматические категории в подкорпусе «Новости»</h2>
    <table>
        <tr>
            <th>Грамматическая категория</th>
            <th>Абсолютная частота (F)</th>
            <th>Относительная частота (f)</th>
        </tr>
        {grammar_rows}
        <tr class="total-row">
            <td>ИТОГО</td>
            <td>{total_abs:,}</td>
            <td>{total_rel:.4f}</td>
        </tr>
    </table>
</div>

<div class="card">
    <h2>Выводы по грамматическим категориям</h2>
    {grammar_conclusions}
</div>

<div class="card">
    <h2>Общие выводы</h2>
    <div class="conclusion">
        Новостной подкорпус характеризуется высокой долей
        существительных (27%) и предлогов (10%).
    </div>
    <div class="conclusion">
        Снижение глаголов и местоимений отражает объективность
        новостного повествования.
    </div>
    <div class="conclusion">
        Рост причастий и слова «год» указывает на официально-деловой оттенок.
    </div>
</div>

<div class="footer">
    Отчёт сгенерирован автоматически · Python + HTML · красная схема
</div>

</body>
</html>
"""

def format_word_rows(results):
    rows = []
    for r in results:
        dev = r["deviation"]
        cls = "pos" if dev >= 0 else "neg"
        sign = "+" if dev >= 0 else ""
        rows.append(
            f"<tr><td><b>{r['word']}</b></td>"
            f"<td>{r['chs']:.4f}</td>"
            f"<td>{r['abs']:,}</td>"
            f"<td>{r['nkrya']:.4f}</td>"
            f"<td class='{cls}'>{sign}{dev:.0f}%</td></tr>"
        )
    return "\n".join(rows)

def format_grammar_rows(results):
    rows = []
    for r in results:
        rows.append(
            f"<tr><td style='text-align:left'>{r['category']}</td>"
            f"<td>{r['abs']:,}</td>"
            f"<td>{r['rel']:.4f}</td></tr>"
        )
    return "\n".join(rows)

def format_conclusions(conclusions):
    return "\n".join(f"<div class='conclusion'>{c}</div>" for c in conclusions)

def main():
    word_results = compute_word_frequencies()
    grammar_results, total_abs = compute_grammar_frequencies()
    total_rel = total_abs / CORPUS_SIZE

    html = HTML_TEMPLATE.format(
        corpus_size=CORPUS_SIZE,
        word_rows=format_word_rows(word_results),
        word_conclusions=format_conclusions(analyze_word_deviations(word_results)),
        grammar_rows=format_grammar_rows(grammar_results),
        grammar_conclusions=format_conclusions(analyze_grammar_features(grammar_results)),
        total_abs=total_abs,
        total_rel=total_rel,
    )

    with open("report.html", "w", encoding="utf-8") as f:
        f.write(html)

    print("Отчёт сохранён: report.html")

if __name__ == "__main__":
    main()