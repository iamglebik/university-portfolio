# -*- coding: utf-8 -*-
"""
Сбор корпуса из нескольких источников с маркерами и кэшем.

В корпусе каждый источник обёрнут маркерами:
    <<<SOURCE:name>>>
    ...токены...
    <<<END:name>>>

Мусор (служебные страницы Википедии, шаблоны, категории, ссылки
на внешние источники) отсекается на этапе обхода.
"""
import os
import re
import csv
import requests
import wikipediaapi

from tokenizer import tokenize, tokenize_and_lemmatize
from dictionary import FrequencyDictionary, is_good_token

DATA_DIR = os.path.join(os.path.dirname(__file__), "data")
CACHE_DIR = os.path.join(DATA_DIR, "_cache")
os.makedirs(CACHE_DIR, exist_ok=True)

LANG_CODES = {"ru": "ru", "en": "en", "fr": "fr"}

# --- Пропорции источников (сумма = 1.0) ---------------------------------
WEIGHTS = {
    "wikipedia": 0.45,
    "gutenberg": 0.20,
    "wikinews":  0.10,
    "tatoeba":   0.25,
}

TARGET_WORDS = 5_000_000

# --- Лимиты обхода -------------------------------------------------------
MAX_WORDS_PER_PAGE = 20_000
MIN_WORDS_PER_PAGE = 200
MAX_LINKS_PER_PAGE = 50
MAX_ARTICLES_PER_TOPIC = 60

# --- Топики --------------------------------------------------------------
TOPICS = {
    "ru": [
        "Россия", "Москва", "Санкт-Петербург", "Литература", "Наука",
        "История", "Физика", "Математика", "Музыка", "Искусство",
        "Космос", "Биология", "Химия", "Спорт", "Кино", "Философия",
        "Экономика", "География", "Медицина", "Технология",
        "Кулинария", "Сельское хозяйство", "Право", "Психология",
        "Архитектура", "Транспорт", "Образование", "Религия",
        "Экология", "Информатика",
        "СССР", "Русский язык", "Театр", "Живопись", "Астрономия",
        "Геология", "Военное дело", "Мода", "Железная дорога",
        "Политика", "Социология", "Лингвистика", "Кибернетика",
        "Журналистика", "Библиотека", "Авиация", "Металлургия",
        "Энергетика", "Строительство", "Пищевая промышленность",
        "Литературная критика", "Археология", "Этнография",
        "Фольклор", "Фотография",
    ],
    "en": [
        "Russia", "Moscow", "Literature", "Science", "History",
        "Physics", "Mathematics", "Music", "Art", "Space",
        "Biology", "Chemistry", "Sport", "Film", "Philosophy",
        "Economics", "Geography", "Medicine", "Technology", "Language",
        "Cooking", "Agriculture", "Law", "Psychology",
        "Architecture", "Transport", "Education", "Religion",
        "Environment", "Computing",
        "Photography", "Journalism", "Astronomy", "Geology",
        "Military", "Fashion", "Rail transport", "Politics",
        "Sociology", "Linguistics",
    ],
    "fr": [
        "France", "Paris", "Littérature", "Science", "Histoire",
        "Physique", "Mathématiques", "Musique", "Art", "Espace",
        "Biologie", "Chimie", "Sport", "Cinéma", "Philosophie",
        "Économie", "Géographie", "Médecine", "Technologie", "Langue",
        "Cuisine", "Agriculture", "Droit", "Psychologie",
        "Architecture", "Transport", "Éducation", "Religion",
        "Environnement", "Informatique",
        "Photographie", "Journalisme", "Astronomie", "Géologie",
        "Militaire", "Mode", "Chemin de fer", "Politique",
        "Sociologie", "Linguistique",
    ],
}

# =========================================================================
# Фильтр ссылок и заголовков
# =========================================================================
_BAD_LINK_RE = re.compile(
    r"^[.\-_0-9]"
    r"|^\d"
    r"|^(год|годы|год в|year|years?|année|années)\b"
    r"|^список\b|^list of\b|^liste "
    r"|^категория:|^category:|^catégorie:"
    r"|^файл:|^file:|^fichier:"
    r"|^википедия:|^wikipedia:|^wikipédia:"
    r"|^шаблон:|^template:|^modèle:"
    r"|^портал:|^portal:|^portail:"
    r"|^обсуждение:|^talk:|^discussion:"
    r"|^участник:|^user:|^utilisateur:"
    r"|^incubator:|^special:|^служебная:"
    r"|^к:",
    re.IGNORECASE,
)

# Страницы-значения / стабы, которые нельзя брать
_BAD_PAGE_PREFIX = (
    "википедия:", "wikipedia:", "wikipédia:",
    "шаблон:", "template:", "modèle:",
    "категория:", "category:", "catégorie:",
    "файл:", "file:", "fichier:",
    "портал:", "portal:", "portail:",
    "обсуждение:", "talk:", "discussion:",
    "участник:", "user:", "utilisateur:",
    "incubator:", "special:", "служебная:",
)


def _is_good_link(title: str) -> bool:
    if not title:
        return False
    t = title.strip()
    if len(t) < 3:
        return False
    if _BAD_LINK_RE.search(t):
        return False
    return True


def _is_good_page_title(title: str) -> bool:
    if not title:
        return False
    tl = title.strip().lower()
    for p in _BAD_PAGE_PREFIX:
        if tl.startswith(p):
            return False
    return True


# =========================================================================
# 1. Wikipedia
# =========================================================================
def _fetch_wikipedia(lang: str, target_words: int) -> list[str]:
    wiki = wikipediaapi.Wikipedia(
        language=LANG_CODES[lang],
        user_agent="LabCorpusBuilder/3.2 (educational project)",
    )
    tokens_out: list[str] = []
    visited: set = set()
    total = 0

    def walk(page, depth=0, max_depth=1, topic_budget=None):
        nonlocal total
        if depth > max_depth or total >= target_words:
            return 0

        title = (page.title or "").strip()
        if not _is_good_page_title(title):
            return 0

        try:
            pid = page.pageid
        except Exception:
            pid = None
        key = pid if pid else title.lower()
        if not key or key in visited:
            return 0
        visited.add(key)

        try:
            text = page.text or ""
        except Exception:
            return 0
        if not text:
            return 0

        # отсечь страницы-значения и списки
        head = text[:300].lower()
        if ("{{неоднозначность" in head or "может означать" in head
                or head.startswith("{{список") or "list of" in head[:100]):
            return 0

        toks = tokenize(text, lang=lang, remove_stopwords=False)
        toks = [t for t in toks if is_good_token(t)]
        if len(toks) < MIN_WORDS_PER_PAGE:
            return 0
        if len(toks) > MAX_WORDS_PER_PAGE:
            toks = toks[:MAX_WORDS_PER_PAGE]

        tokens_out.extend(toks)
        total += len(toks)
        taken = 1
        print(f"  [wiki/{lang}] {title[:60]:60} | всего: {total:,}")

        links = [p for p in sorted(page.links.values(), key=lambda x: x.title or "")
                 if _is_good_link(p.title or "")]
        for link in links[:MAX_LINKS_PER_PAGE]:
            if total >= target_words:
                break
            if topic_budget is not None and taken >= topic_budget:
                break
            try:
                taken += walk(link, depth + 1, max_depth, topic_budget)
            except Exception:
                continue
        return taken

    for topic in TOPICS[lang]:
        if total >= target_words:
            break
        page = wiki.page(topic)
        if page.exists() and _is_good_page_title(page.title or ""):
            walk(page, max_depth=1, topic_budget=MAX_ARTICLES_PER_TOPIC)

    return tokens_out


# =========================================================================
# 2. Gutenberg
# =========================================================================
GUTENBERG_BOOKS = {
    "en": [1342, 84, 11, 1661, 2701, 98, 2600, 1400, 174, 345,
           1952, 1232, 2542, 2554, 6130, 5200, 1680, 110, 43, 36,
           120, 219, 158, 768, 30254],
    "fr": [17489, 17989, 14156, 17491, 17492, 17493, 17494, 17495,
           464, 465, 466, 467, 468, 469, 470, 471,
           17496, 17497, 17498, 17499],
    "ru": [30774, 30775, 30776, 30777, 30778, 30779, 30780, 30781,
           2600, 1399, 28054, 30782, 30783, 30784, 30785, 30786,
           30787, 30788, 30789, 30790, 30791, 30792, 30793, 30794, 30795],
}
GUTENBERG_URLS = [
    "https://www.gutenberg.org/files/{id}/{id}-0.txt",
    "https://www.gutenberg.org/cache/epub/{id}/pg{id}.txt",
    "http://aleph.gutenberg.org/{d1}/{d2}/{id}/{id}-0.txt",
]


def _gutenberg_urls(book_id: int):
    s = str(book_id)
    if len(s) >= 3:
        d1, d2 = s[:-2], s[-2:-1]
    else:
        d1, d2 = "0", "0"
    for tpl in GUTENBERG_URLS:
        if "{d1}" in tpl:
            yield tpl.format(id=book_id, d1=d1, d2=d2)
        else:
            yield tpl.format(id=book_id)


def _download_gutenberg_book(book_id: int, lang: str) -> str | None:
    cache_path = os.path.join(CACHE_DIR, f"gutenberg_{lang}_{book_id}.txt")
    if os.path.exists(cache_path) and os.path.getsize(cache_path) > 1000:
        with open(cache_path, "r", encoding="utf-8", errors="ignore") as f:
            return f.read()
    for url in _gutenberg_urls(book_id):
        try:
            r = requests.get(url, timeout=30)
            if r.status_code == 200 and len(r.text) > 1000:
                with open(cache_path, "w", encoding="utf-8") as f:
                    f.write(r.text)
                print(f"  [gutenberg/{lang}] книга {book_id} скачана ({len(r.text):,} байт)")
                return r.text
        except requests.RequestException:
            continue
    print(f"  [gutenberg/{lang}] книга {book_id} недоступна")
    return None


def _fetch_gutenberg(lang: str, target_words: int) -> list[str]:
    tokens_out: list[str] = []
    total = 0
    for book_id in GUTENBERG_BOOKS.get(lang, []):
        if total >= target_words:
            break
        text = _download_gutenberg_book(book_id, lang)
        if not text:
            continue
        toks = tokenize(text, lang=lang, remove_stopwords=False)
        toks = [t for t in toks if is_good_token(t)]
        tokens_out.extend(toks)
        total += len(toks)
        print(f"  [gutenberg/{lang}] книга {book_id}: {len(toks):,} токенов "
              f"(итого {total:,})")
    return tokens_out


# =========================================================================
# 3. Wikinews
# =========================================================================
WIKINEWS_CATEGORIES = {
    "en": ["Politics and conflicts", "Science and technology",
           "Economy and business", "Culture and entertainment",
           "Sports", "Environment", "Health", "Disasters and accidents",
           "Education", "Law and crime"],
    "ru": ["Политика", "Наука и техника", "Экономика", "Культура",
           "Спорт", "Общество", "Происшествия", "Медицина",
           "Экология", "Образование", "Право", "Выборы"],
    "fr": ["Politique", "Science et technologie", "Économie", "Culture",
           "Sport", "Société", "Catastrophes", "Santé",
           "Environnement", "Éducation", "Droit", "Élections"],
}


def _fetch_wikinews(lang: str, target_words: int) -> list[str]:
    try:
        wiki = wikipediaapi.Wikipedia(
            language=LANG_CODES[lang] + ".wikinews",
            user_agent="LabCorpusBuilder/3.2 (educational project)",
        )
    except Exception as e:
        print(f"  [wikinews/{lang}] недоступен: {e}")
        return []

    tokens_out: list[str] = []
    total = 0
    seeds = WIKINEWS_CATEGORIES.get(lang, []) + [
        "Main Page", "Главная страница", "Page d'accueil",
    ]
    visited: set = set()

    def take(page, depth=0, max_depth=2):
        nonlocal total
        if depth > max_depth or total >= target_words:
            return
        title = (page.title or "").strip()
        if not _is_good_page_title(title):
            return
        try:
            pid = page.pageid
        except Exception:
            pid = None
        key = pid if pid else title.lower()
        if not key or key in visited:
            return
        visited.add(key)

        try:
            text = page.text or ""
        except Exception:
            return
        if not text:
            return
        toks = tokenize(text, lang=lang, remove_stopwords=False)
        toks = [t for t in toks if is_good_token(t)]
        if not toks:
            return
        tokens_out.extend(toks)
        total += len(toks)
        print(f"  [wikinews/{lang}] {title[:60]:60} | всего: {total:,}")

        links = [p for p in sorted(page.links.values(), key=lambda x: x.title or "")
                 if _is_good_link(p.title or "")]
        for link in links[:MAX_LINKS_PER_PAGE]:
            if total >= target_words:
                break
            try:
                take(link, depth + 1, max_depth)
            except Exception:
                continue

    for seed in seeds:
        if total >= target_words:
            break
        page = wiki.page(seed)
        if page.exists():
            take(page)

    return tokens_out


# =========================================================================
# 4. Tatoeba
# =========================================================================
TATOEBA_URL = "https://downloads.tatoeba.org/exports/sentences.tar.bz2"
TATOEBA_CACHE = os.path.join(CACHE_DIR, "sentences.csv")
TATOEBA_LANG_MAP = {"ru": "rus", "en": "eng", "fr": "fra"}


def _ensure_tatoeba_cache():
    if os.path.exists(TATOEBA_CACHE) and os.path.getsize(TATOEBA_CACHE) > 1000:
        return
    print("  [tatoeba] скачиваю базу предложений (один раз, ~500 МБ)...")
    r = requests.get(TATOEBA_URL, stream=True, timeout=120)
    r.raise_for_status()
    with open(TATOEBA_CACHE, "wb") as f:
        for chunk in r.iter_content(chunk_size=1 << 20):
            f.write(chunk)
    print(f"  [tatoeba] сохранено {os.path.getsize(TATOEBA_CACHE):,} байт")


def _fetch_tatoeba(lang: str, target_words: int) -> list[str]:
    _ensure_tatoeba_cache()
    code = TATOEBA_LANG_MAP.get(lang)
    if not code:
        return []

    tokens_out: list[str] = []
    total = 0
    with open(TATOEBA_CACHE, "r", encoding="utf-8", errors="ignore") as f:
        reader = csv.reader(f, delimiter="\t")
        for row in reader:
            if len(row) < 3 or row[1] != code:
                continue
            toks = tokenize(row[2], lang=lang, remove_stopwords=False)
            toks = [t for t in toks if is_good_token(t)]
            if not toks:
                continue
            tokens_out.extend(toks)
            total += len(toks)
            if total >= target_words:
                break
    print(f"  [tatoeba/{lang}] собрано {total:,} токенов "
          f"(лимит {target_words:,})")
    return tokens_out


# =========================================================================
# Кэш по источникам
# =========================================================================
SOURCES = {
    "wikipedia": _fetch_wikipedia,
    "gutenberg": _fetch_gutenberg,
    "wikinews":  _fetch_wikinews,
    "tatoeba":   _fetch_tatoeba,
}


def _source_cache_path(source: str, lang: str) -> str:
    return os.path.join(CACHE_DIR, f"src_{source}_{lang}.txt")


def _load_cached_source(source: str, lang: str, need: int) -> list[str] | None:
    path = _source_cache_path(source, lang)
    if not os.path.exists(path) or os.path.getsize(path) < 1000:
        return None
    with open(path, "r", encoding="utf-8") as f:
        toks = f.read().split()
    if len(toks) >= need * 0.95:
        print(f"  [{source}/{lang}] из кэша: {len(toks):,} токенов")
        return toks[:need]
    print(f"  [{source}/{lang}] кэш мал ({len(toks):,} < {need:,}) — перекачиваю")
    return None


def _save_cached_source(source: str, lang: str, toks: list[str]):
    path = _source_cache_path(source, lang)
    with open(path, "w", encoding="utf-8") as f:
        f.write(" ".join(toks))


# =========================================================================
# Сборка корпуса с маркерами
# =========================================================================
def fetch_corpus(lang: str, target_words: int = TARGET_WORDS) -> str:
    per_source = {name: int(target_words * w) for name, w in WEIGHTS.items()}
    per_source["tatoeba"] = max(per_source["tatoeba"], target_words)

    parts: list[str] = []

    for name, need in per_source.items():
        if need <= 0:
            continue
        print(f"\n=== {name}/{lang}: нужно ~{need:,} токенов ===")

        cached = _load_cached_source(name, lang, need)
        if cached is None:
            try:
                cached = SOURCES[name](lang, need)
            except Exception as e:
                print(f"  [{name}/{lang}] ошибка: {e}")
                cached = []
            _save_cached_source(name, lang, cached)

        parts.append(f"<<<SOURCE:{name}>>>")
        parts.append(" ".join(cached))
        parts.append(f"<<<END:{name}>>>")

    return "\n".join(parts)


def build_corpus(lang: str, target_words: int = TARGET_WORDS):
    os.makedirs(DATA_DIR, exist_ok=True)
    path = os.path.join(DATA_DIR, f"{lang}.txt")
    print(f"\n########## Сбор корпуса для языка: {lang} ##########")
    text = fetch_corpus(lang, target_words)
    with open(path, "w", encoding="utf-8") as f:
        f.write(text)
    print(f"\nСохранено в {path}. Размер: {len(text):,} символов")
    return path


def build_dictionary(lang: str, lemmatize: bool = True):
    corpus_path = os.path.join(DATA_DIR, f"{lang}.txt")
    suffix = "_dict.json" if lemmatize else "_dict_raw.json"
    dict_path = os.path.join(DATA_DIR, f"{lang}{suffix}")

    if not os.path.exists(corpus_path):
        print(f"Корпус {corpus_path} не найден.")
        return None

    with open(corpus_path, "r", encoding="utf-8") as f:
        text = f.read()

    text = re.sub(r"<<<(SOURCE|END):\w+>>>", " ", text)

    d = FrequencyDictionary(lang, dict_path)
    d.data.clear()

    if lemmatize:
        print(f"[{lang}] лемматизация корпуса...")
        tokens = tokenize_and_lemmatize(text, lang, remove_stopwords=False)
        kind = "лемм"
    else:
        print(f"[{lang}] токенизация корпуса (без лемматизации)...")
        tokens = tokenize(text, lang=lang, remove_stopwords=False)
        kind = "словоформ"

    tokens = [t for t in tokens if is_good_token(t)]
    d.data.update(tokens)
    d.save()

    print(
        f"[{lang}] уникальных {kind}: {d.unique_words():,}, "
        f"всего {kind}: {d.total_words():,}"
    )
    return d


if __name__ == "__main__":
    for lang in ("ru", "en", "fr"):
        build_corpus(lang, target_words=TARGET_WORDS)
        build_dictionary(lang, lemmatize=True)
        build_dictionary(lang, lemmatize=False)