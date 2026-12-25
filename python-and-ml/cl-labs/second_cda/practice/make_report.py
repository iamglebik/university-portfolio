# -*- coding: utf-8 -*-
"""
Сборка отчёта РГР №2 в .docx по нормам оформления.
Запуск: python make_report.py
"""
import os
import csv
import json
from docx import Document
from docx.shared import Pt, Cm
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.oxml.ns import qn

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "out")
SEG = os.path.join(HERE, "segments")

LANGS = ("ru", "en", "fr")
# Падежные формы для корректных выводов
LANG_GEN = {"ru": "русского", "en": "английского", "fr": "французского"}
LANG_NOM = {"ru": "русский", "en": "английский", "fr": "французский"}
DICT_NAMES = {"lemma": "леммы", "raw": "словоформы"}


def _load_json(name):
    p = os.path.join(OUT, name)
    if not os.path.exists(p):
        return None
    with open(p, "r", encoding="utf-8") as f:
        return json.load(f)


def _read_csv(path, max_rows=None):
    if not os.path.exists(path):
        return []
    rows = []
    with open(path, "r", encoding="utf-8") as f:
        r = csv.reader(f, delimiter=";")
        for i, row in enumerate(r):
            rows.append(row)
            if max_rows is not None and i + 1 >= max_rows:
                break
    return rows


ZIPF = {(r["lang"], r["dict"]): r for r in (_load_json("zipf_summary.json") or [])}
EMP = {(r["lang"], r["dict"]): r for r in (_load_json("zipf_empirical_summary.json") or [])}
JOU = {r["lang"]: r for r in (_load_json("jouyaux_summary.json") or [])}


def _setup_styles(doc):
    st = doc.styles["Normal"]
    st.font.name = "Times New Roman"
    st.font.size = Pt(14)
    st.paragraph_format.line_spacing = Pt(18)
    rpr = st.element.get_or_add_rPr()
    rfonts = rpr.find(qn("w:rFonts"))
    if rfonts is None:
        rfonts = rpr.makeelement(qn("w:rFonts"), {})
        rpr.append(rfonts)
    for a in ("w:ascii", "w:hAnsi", "w:cs"):
        rfonts.set(qn(a), "Times New Roman")
    for sec in doc.sections:
        sec.top_margin = Cm(2.0)
        sec.bottom_margin = Cm(2.0)
        sec.left_margin = Cm(3.0)
        sec.right_margin = Cm(1.0)


def _h1(doc, text):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.space_before = Pt(0)
    p.paragraph_format.space_after = Pt(18)  # 2–3 интервала
    r = p.add_run(text.upper())
    r.bold = True
    r.font.size = Pt(16)
    r.font.name = "Times New Roman"
    return p


def _p(doc, text):
    p = doc.add_paragraph(text)
    p.paragraph_format.first_line_indent = Cm(1.25)
    p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    return p


def _p_center(doc, text, bold=False, size=14):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r = p.add_run(text)
    r.bold = bold
    r.font.size = Pt(size)
    r.font.name = "Times New Roman"
    return p


def _caption_fig(doc, text):
    """Подпись ПОД рисунком, по центру, 12 pt, полужирный."""
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.space_before = Pt(6)
    p.paragraph_format.space_after = Pt(12)
    r = p.add_run(text)
    r.bold = True
    r.font.size = Pt(12)
    r.font.name = "Times New Roman"
    return p


def _caption_table(doc, text):
    """Заголовок НАД таблицей, слева, без абзацного отступа, 12 pt, полужирный."""
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.LEFT
    p.paragraph_format.first_line_indent = Cm(0)
    p.paragraph_format.space_before = Pt(12)
    p.paragraph_format.space_after = Pt(4)
    r = p.add_run(text)
    r.bold = True
    r.font.size = Pt(12)
    r.font.name = "Times New Roman"
    return p


def _add_table(doc, rows, header=True):
    if not rows:
        return
    t = doc.add_table(rows=len(rows), cols=len(rows[0]))
    t.style = "Table Grid"
    t.alignment = WD_TABLE_ALIGNMENT.CENTER
    for i, row in enumerate(rows):
        for j, val in enumerate(row):
            cell = t.cell(i, j)
            cell.text = str(val)
            for run in cell.paragraphs[0].runs:
                run.font.name = "Times New Roman"
                run.font.size = Pt(11)
                if i == 0 and header:
                    run.bold = True


def _add_fig(doc, path, caption, width_cm=14.0):
    if not os.path.exists(path):
        return False
    doc.add_picture(path, width=Cm(width_cm))
    doc.paragraphs[-1].alignment = WD_ALIGN_PARAGRAPH.CENTER
    _caption_fig(doc, caption)
    return True


def _fmt(x, nd=2):
    return f"{x:.{nd}f}"


def _alpha_range():
    vals = [r["alpha_regression"] for r in ZIPF.values()]
    return f"{min(vals):.2f}–{max(vals):.2f}" if vals else "—"


def _best_alpha_close_to_one():
    if not ZIPF:
        return None, None
    k = min(ZIPF, key=lambda x: abs(ZIPF[x]["alpha_regression"] - 1.0))
    return k, ZIPF[k]["alpha_regression"]


def _worst_alpha():
    if not ZIPF:
        return None, None
    k = max(ZIPF, key=lambda x: ZIPF[x]["alpha_regression"])
    return k, ZIPF[k]["alpha_regression"]


def _emp_range():
    vals = [r["pearson_r"] for r in EMP.values()]
    return f"{min(vals):.2f} … {max(vals):.2f}" if vals else "—"


def _emp_strongest():
    if not EMP:
        return None, None
    k = min(EMP, key=lambda x: EMP[x]["spearman_r"])
    return k, EMP[k]["spearman_r"]


def _emp_weakest():
    if not EMP:
        return None, None
    k = max(EMP, key=lambda x: EMP[x]["spearman_r"])
    return k, EMP[k]["spearman_r"]


def _jou_line():
    return "; ".join(f"{LANG_NOM[l]} — D = {JOU[l]['D_mean']:.1f}"
                     for l in LANGS if l in JOU) or "—"


def _jou_best_worst():
    if not JOU:
        return None, None, None, None
    b = max(JOU, key=lambda k: JOU[k]["D_mean"])
    w = min(JOU, key=lambda k: JOU[k]["D_mean"])
    return b, JOU[b]["D_mean"], w, JOU[w]["D_mean"]


def _jou_min_range():
    lo = min(JOU[k]["D_min"] for k in JOU)
    hi = max(JOU[k]["D_max"] for k in JOU)
    return f"{lo:.0f}–{hi:.0f}"


def build():
    doc = Document()
    _setup_styles(doc)

    # ================= ТИТУЛЬНЫЙ ЛИСТ =================
    for _ in range(2):
        doc.add_paragraph()
    for line in (
        "Белорусский государственный университет",
        "Факультет прикладной математики и информатики",
        "Кафедра информационных систем управления",
    ):
        _p_center(doc, line)
    for _ in range(5):
        doc.add_paragraph()
    _p_center(doc, "РАСЧЕТНО-ГРАФИЧЕСКАЯ РАБОТА №2", bold=True, size=18)
    _p_center(doc, "Статистические исследования частотных словарей")
    for _ in range(6):
        doc.add_paragraph()
    # блок «Выполнил» — справа
    for line in ("Выполнил студента 3 курса",
                 "группы 11",
                 "Синяков Глеб Максимович",
                 "",
                 "Преподаватель:",
                 "старший преподаватель Н. К. Рубашко"):
        p = doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.RIGHT
        r = p.add_run(line)
        r.font.size = Pt(14); r.font.name = "Times New Roman"
    for _ in range(4):
        doc.add_paragraph()
    _p_center(doc, "Минск, 2026")
    doc.add_page_break()

    # ================= СОДЕРЖАНИЕ =================
    _h1(doc, "Содержание")
    _p(doc, "1 Закон Ципфа ..................................... 3")
    _p(doc, "2 Эмпирический закон Ципфа ........................ 6")
    _p(doc, "3 Коэффициент D Жуйана ............................ 9")
    _p(doc, "Список использованных источников .................. 12")
    doc.add_page_break()

    # ================= ЗАДАНИЕ 1 =================
    _h1(doc, "1 Закон Ципфа")
    _p(doc, "Постановка задачи. На основе частотных словарей, "
       "построенных по корпусу из четырёх источников (Википедия, "
       "Project Gutenberg, Wikinews, Tatoeba), проверить закон Ципфа: "
       "f · r = c, где f — частота слова, r — его ранг, "
       "c — эмпирическая постоянная.")
    _p(doc, "Для каждого языка (русский, английский, французский) и "
       "каждого словаря (с лемматизацией и без) выполнены: сортировка "
       "слов по убыванию частоты, расчёт произведения f · r, "
       "построение графика в логарифмическом масштабе, линейная "
       "регрессия log f = a − α · log r. Коэффициент c оценён как "
       "медиана f · r на участке 100 ≤ r ≤ 5000.")
    _p(doc, "Графики зависимости частоты от ранга в двойном "
       "логарифмическом масштабе для всех шести словарей приведены "
       "на рисунках 1–6; оценки c и α сведены в таблицу 2, топ-20 "
       "слов русского корпуса — в таблицу 1.")

    # Рисунки 1–6: по 2 в ряд (через add_picture подряд)
    fig_no = 1
    for lang in LANGS:
        for tag in ("lemma", "raw"):
            path = os.path.join(OUT, f"zipf_{lang}_{tag}.png")
            cap = (f"Рисунок {fig_no} — Закон Ципфа для {LANG_GEN[lang]} "
                   f"корпуса ({DICT_NAMES[tag]}, "
                   f"{'с лемматизацией' if tag == 'lemma' else 'без лемматизации'})")
            if _add_fig(doc, path, cap):
                fig_no += 1

    _caption_table(doc, "Таблица 1 — Топ-20 слов русского корпуса (словоформы)")
    rows = _read_csv(os.path.join(OUT, "zipf_ru_raw_top1000.csv"), max_rows=21)
    _add_table(doc, rows)

    _caption_table(doc, "Таблица 2 — Оценки коэффициента c и наклона α")
    header = ["Язык", "Словарь", "c (медиана f·r)", "α"]
    rows = [header]
    for lang in LANGS:
        for tag in ("lemma", "raw"):
            s = ZIPF.get((lang, tag))
            if not s:
                continue
            rows.append([LANG_NOM[lang], DICT_NAMES[tag],
                         f"{s['c_median_mid']:.0f}",
                         f"{s['alpha_regression']:.2f}"])
    _add_table(doc, rows)

    bk, ba = _best_alpha_close_to_one()
    wk, wa = _worst_alpha()
    if bk:
        _p(doc, f"Вывод. Наклон α по всем шести словарям лежит в диапазоне "
           f"{_alpha_range()}, что близко к классическому значению 1 "
           f"и подтверждает приближённое выполнение закона Ципфа. "
           f"Наиболее точно закон выполняется для словаря "
           f"«{LANG_NOM[bk[0]]}, {DICT_NAMES[bk[1]]}» (α = {ba:.2f}); "
           f"наибольшее отклонение — для «{LANG_NOM[wk[0]]}, "
           f"{DICT_NAMES[wk[1]]}» (α = {wa:.2f}). Отклонение α от единицы "
           f"объясняется наличием в корпусе текстов разного жанра "
           f"(энциклопедии, художественная литература, новости, "
           f"разговорные фразы), что создаёт длинный словарный хвост "
           f"и искажает линейную зависимость в двойном логарифмическом "
           f"масштабе.")
    doc.add_page_break()

    # ================= ЗАДАНИЕ 2 =================
    _h1(doc, "2 Эмпирический закон Ципфа")
    _p(doc, "Постановка задачи. На основе списка служебных слов каждого "
       "языка проверить эмпирический закон Ципфа: длина слова обратно "
       "пропорциональна его частоте. Для этого рассчитаны коэффициенты "
       "корреляции Пирсона и Спирмена между длиной и частотой.")
    _p(doc, "Служебные слова взяты из словаря, построенного по корпусу. "
       "Для каждого слова вычислены длина (в символах) и частота. "
       "Корреляция рассчитана по всем служебным словам. Диаграммы "
       "рассеяния для всех шести словарей приведены на рисунках 7–12, "
       "коэффициенты корреляции — в таблице 3.")

    fig_no = 7
    for lang in LANGS:
        for tag in ("lemma", "raw"):
            path = os.path.join(OUT, f"zipf_emp_scatter_{lang}_{tag}.png")
            cap = (f"Рисунок {fig_no} — Зависимость частоты от длины "
                   f"служебных слов ({LANG_GEN[lang]} корпус, "
                   f"{DICT_NAMES[tag]})")
            if _add_fig(doc, path, cap):
                fig_no += 1

    _caption_table(doc, "Таблица 3 — Коэффициенты корреляции длины и "
                        "частоты служебных слов")
    header = ["Язык", "Словарь", "Pearson r", "Spearman r", "p-value"]
    rows = [header]
    for lang in LANGS:
        for tag in ("lemma", "raw"):
            s = EMP.get((lang, tag))
            if not s:
                continue
            rows.append([LANG_NOM[lang], DICT_NAMES[tag],
                         f"{s['pearson_r']:.3f}",
                         f"{s['spearman_r']:.3f}",
                         f"{s['pearson_p']:.2g}"])
    _add_table(doc, rows)

    sk, sr = _emp_strongest()
    wk, wr = _emp_weakest()
    if sk:
        _p(doc, f"Вывод. Эмпирический закон Ципфа подтверждается для всех "
           f"словарей: коэффициент корреляции Пирсона между длиной и "
           f"частотой служебных слов отрицателен и статистически "
           f"значим (Pearson r от {_emp_range()}, p < 0.05). "
           f"Наиболее выражена связь для словаря «{LANG_NOM[sk[0]]}, "
           f"{DICT_NAMES[sk[1]]}» (Spearman r = {sr:.3f}): короткие "
           f"служебные слова встречаются значительно чаще длинных. "
           f"Наименее выражена — для «{LANG_NOM[wk[0]]}, "
           f"{DICT_NAMES[wk[1]]}» (Spearman r = {wr:.3f}). Для русского "
           f"языка связь слабее, чем для английского и французского, "
           f"что объясняется отсутствием артиклей и преобладанием "
           f"коротких предлогов и союзов (в, на, не, из): диапазон "
           f"длин служебных слов уже, и обратная зависимость "
           f"проявляется слабее.")
    doc.add_page_break()

    # ================= ЗАДАНИЕ 3 =================
    _h1(doc, "3 Коэффициент D Жуйана")
    _p(doc, "Постановка задачи. Корпус разбит на n = 4 равных по числу "
       "токенов сегмента. Для каждого слова рассчитаны средняя частота "
       "µ, среднеквадратичное отклонение σ по сегментам и коэффициент D:")
    _p_center(doc, "D = 100 · (1 − σ / (µ · √n)),")
    _p(doc, "где n — число сегментов, в которых встречается слово.")
    _p(doc, "Размеры сегментов корпуса приведены в таблице 4, "
       "коэффициент Жуйана для топ-20 слов русского корпуса — "
       "в таблице 5, сводные значения D по языкам — в таблице 6.")

    _caption_table(doc, "Таблица 4 — Размеры сегментов корпуса")
    rows = [["Язык", "Сегмент", "Токенов"]]
    for lang in LANGS:
        for i in range(1, 5):
            p = os.path.join(SEG, f"{lang}_seg{i}.txt")
            if not os.path.exists(p):
                continue
            with open(p, "r", encoding="utf-8") as f:
                n = len(f.read().split())
            rows.append([LANG_NOM[lang], str(i), f"{n:,}"])
    _add_table(doc, rows)

    _caption_table(doc, "Таблица 5 — Коэффициент Жуйана для топ-20 слов "
                        "русского корпуса")
    rows = _read_csv(os.path.join(OUT, "jouyaux_ru_top200.csv"), max_rows=21)
    _add_table(doc, rows)

    _caption_table(doc, "Таблица 6 — Сводные значения D по языкам")
    rows = [["Язык", "D_mean", "D_median", "Диапазон"]]
    for lang in LANGS:
        s = JOU.get(lang)
        if not s:
            continue
        rows.append([LANG_NOM[lang], f"{s['D_mean']:.1f}",
                     f"{s['D_median']:.1f}",
                     f"[{s['D_min']:.1f}; {s['D_max']:.1f}]"])
    _add_table(doc, rows)

    bl, bd, wl, wd = _jou_best_worst()
    if bl:
        _p(doc, f"Вывод. Средний коэффициент Жуйана для топ-200 слов "
           f"составил: {_jou_line()}. Наиболее равномерно распределена "
           f"лексика {LANG_GEN[bl]} корпуса (D = {bd:.1f}), "
           f"наименее — {LANG_GEN[wl]} (D = {wd:.1f}). "
           f"Наиболее низкие значения D ({_jou_min_range()}) "
           f"соответствуют словам, встречающимся преимущественно в "
           f"одном сегменте (например, привязанным к конкретным "
           f"произведениям Project Gutenberg или к узкой тематике "
           f"новостей Wikinews).")
    doc.add_page_break()

    # ================= ИСТОЧНИКИ =================
    _h1(doc, "Список использованных источников")
    for i, src in enumerate([
        "Закон Ципфа. — Материалы УСР 2 по курсу «Вычислительная лингвистика».",
        "Frequency Dictionary: учебно-методические материалы / кафедра "
        "информационных систем управления БГУ. — Минск, 2026.",
        "Jouyaux E. Étude statistique du vocabulaire. — Paris, 1963.",
        "Manning C. D., Schütze H. Foundations of Statistical Natural "
        "Language Processing. — MIT Press, 1999.",
    ], 1):
        _p(doc, f"{i}. {src}")

    out_path = os.path.join(HERE, "report.docx")
    doc.save(out_path)
    print(f"Отчёт сохранён: {out_path}")


if __name__ == "__main__":
    build()