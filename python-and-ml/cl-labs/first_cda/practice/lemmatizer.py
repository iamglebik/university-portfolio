# -*- coding: utf-8 -*-
"""
Лемматизатор: pymorphy3 (приоритет) / pymorphy2 (fallback) для русского,
simplemma для английского и французского.
"""
_MORPH = None
_MORPH_BACKEND = None

try:
    import pymorphy3
    _MORPH = pymorphy3.MorphAnalyzer()
    _MORPH_BACKEND = "pymorphy3"
    print("[lemmatizer] используется pymorphy3")
except Exception as e3:
    try:
        import pymorphy2
        _MORPH = pymorphy2.MorphAnalyzer()
        _MORPH_BACKEND = "pymorphy2"
        print("[lemmatizer] используется pymorphy2")
    except Exception as e2:
        print(f"[lemmatizer] pymorphy недоступен: {e3} / {e2}")
        _MORPH = None

try:
    import simplemma
    _HAS_SIMPLEMMA = True
except Exception:
    _HAS_SIMPLEMMA = False
    print("[lemmatizer] simplemma недоступен — en/fr НЕ будут лемматизированы")


class Lemmatizer:
    def __init__(self):
        self._cache: dict[tuple[str, str], str] = {}

    def lemmatize(self, words: list[str], lang: str) -> list[str]:
        if lang == "ru" and _MORPH is not None:
            return [self._lemma_ru(w) for w in words]
        if lang in ("en", "fr") and _HAS_SIMPLEMMA:
            return self._lemma_simplemma(words, lang)
        return list(words)

    def _lemma_ru(self, w: str) -> str:
        key = ("ru", w)
        cached = self._cache.get(key)
        if cached is not None:
            return cached
        try:
            # ВАЖНО: .lower() — pymorphy3 чувствителен к регистру,
            # иначе "Россия" -> "росся", "Федерация" -> "федёр".
            lemma = _MORPH.parse(w.lower())[0].normal_form
        except Exception:
            lemma = w.lower()
        self._cache[key] = lemma
        return lemma

    def _lemma_simplemma(self, words: list[str], lang: str) -> list[str]:
        out = []
        cache = self._cache
        for w in words:
            key = (lang, w)
            lemma = cache.get(key)
            if lemma is None:
                try:
                    lemma = simplemma.lemmatize(w, lang=lang)
                except Exception:
                    lemma = w
                cache[key] = lemma
            out.append(lemma)
        return out


_LEMMATIZER: Lemmatizer | None = None


def get_lemmatizer() -> Lemmatizer:
    global _LEMMATIZER
    if _LEMMATIZER is None:
        _LEMMATIZER = Lemmatizer()
    return _LEMMATIZER