# -*- coding: utf-8 -*-
import re
import html
import unicodedata

from lemmatizer import get_lemmatizer

TAG_RE = re.compile(r"<[^>]+>")
ENTITY_RE = re.compile(r"&(?:[a-zA-Z]+|#\d+|#x[0-9a-fA-F]+);")
URL_RE = re.compile(r"https?://\S+|www\.\S+|\S+@\S+\.\S+")

WIKI_CRUFT_RE = re.compile(
    r"\{\{[^{}]*\}\}"
    r"|\[\[(?:File|Image|Category):[^\]]*\]\]"
    r"|(?s:<ref[^>]*>.*?</ref>)|<ref[^>]*/>"
    r"|(?s:<!--.*?-->)",
    re.IGNORECASE,
)

RU_WORD_RE = re.compile(r"[А-Яа-яЁё]+(?:[-'’][А-Яа-яЁё]+)*", re.UNICODE)
LATIN_WORD_RE = re.compile(
    r"[A-Za-z\u00C0-\u024F]+(?:[-'’][A-Za-z\u00C0-\u024F]+)*", re.UNICODE
)

STOP_WORDS = {
    "ru": set("""
        и в во не что он на я с со как а то все она так его но да ты к у же
        вы за бы по только ее мне было вот от меня еще нет о из ему теперь
        когда даже ну вдруг ли если уже или ни быть был него до вас нибудь
        опять уж вам ведь там потом себя ничего ей может они тут где есть
        надо ней для мы тебя их чем была сам чтоб без будто чего раз тоже
        себе под будет ж тогда кто этот того потому этого какой совсем ним
        здесь этом один почти мой тем чтобы нее сейчас были куда зачем всех
        никогда можно при наконец два об другой хоть после над больше тот
        через эти нас про всего них какая много разве три эту моя впрочем
        хорошо свою этой перед иногда лучше чуть том нельзя такой им более
        всегда конечно всю между это
    """.split()),
    "en": set("""
        a an the and or but if while of to in on at by for with about
        against between into through during before after above below
        from up down out off over under again further then once here
        there when where why how all any both each few more most other
        some such no nor not only own same so than too very s t can will
        just don should now is are was were be been being have has had
        do does did doing i you he she it we they me him her us them my
        your his its our their this that these those am
    """.split()),
    "fr": set("""
        le la les un une des du de d au aux à et ou mais si alors que
        qui quoi dont où quand comment pourquoi ce cet cette ces son sa
        ses leur leurs mon ma mes ton ta tes notre nos votre vos je tu
        il elle on nous vous ils elles me te se lui y en est sont était
        étaient être avoir ai as a avons avez ont avait avaient fais
        fait faire pour par dans sur sous avec sans vers chez entre
        plus moins très bien mal ne pas non oui c est
    """.split()),
}

SHORT_KEEP = {
    "ru": {"в", "и", "с", "к", "у", "о", "я", "а"},
    "en": {"a", "i"},
    "fr": {"à", "a", "y"},
}


def clean_text(text: str) -> str:
    if not text:
        return ""
    text = html.unescape(text)
    text = TAG_RE.sub(" ", text)
    text = ENTITY_RE.sub(" ", text)
    text = URL_RE.sub(" ", text)
    text = WIKI_CRUFT_RE.sub(" ", text)
    text = unicodedata.normalize("NFC", text)
    text = text.replace("\u2019", "'").replace("\u2018", "'")
    text = text.replace("\u2014", " ").replace("\u2013", " ")
    text = text.replace("\u00ad", "")
    text = text.replace("\u00a0", " ")
    return text


def _filter_by_alphabet(tokens, lang: str):
    if lang == "ru":
        return [t for t in tokens if RU_WORD_RE.fullmatch(t)]
    if lang in ("en", "fr"):
        return [t for t in tokens if LATIN_WORD_RE.fullmatch(t)]
    return tokens


def tokenize(text: str, lang: str = None, remove_stopwords: bool = False):
    if not text:
        return []
    text = clean_text(text)

    if lang == "ru":
        tokens = [m.group(0).lower() for m in RU_WORD_RE.finditer(text)]
    elif lang in ("en", "fr"):
        tokens = [m.group(0).lower() for m in LATIN_WORD_RE.finditer(text)]
    else:
        tokens = re.findall(r"[A-Za-z\u00C0-\u024F\u0400-\u04FF]+", text.lower())

    tokens = _filter_by_alphabet(tokens, lang)

    keep = SHORT_KEEP.get(lang, set())
    tokens = [t for t in tokens if len(t) > 1 or t in keep]

    if remove_stopwords and lang in STOP_WORDS:
        stop = STOP_WORDS[lang]
        tokens = [t for t in tokens if t not in stop]

    return tokens


def tokenize_and_lemmatize(text: str, lang: str, remove_stopwords: bool = False):
    """
    Полный пайплайн: очистка -> токенизация -> фильтр алфавита -> лемматизация.
    Если лемматизатор недоступен, вернёт словоформы (fallback).
    """
    words = tokenize(text, lang=lang, remove_stopwords=False)
    if not words:
        return []

    lemmatizer = get_lemmatizer()
    lemmas = lemmatizer.lemmatize(words, lang)

    # защита от пустых строк
    lemmas = [l for l in lemmas if l]

    if remove_stopwords and lang in STOP_WORDS:
        stop = STOP_WORDS[lang]
        lemmas = [l for l in lemmas if l not in stop]

    return lemmas