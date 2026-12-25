# -*- coding: utf-8 -*-
import json
import os
import re
from collections import Counter

# --- Фильтр «плохих» токенов --------------------------------------------
_BAD_PREFIX = re.compile(
    r"^(?:https?://|www\.|doi:|isbn|pdf|ref|cite|archived?|retrieved"
    r"|px|em|span|amp|nbsp|align|center|right|left|colspan|rowspan"
    r"|thumb|frame|infobox|navbox|reflist"
    r"|википедия|wikipedia|wikipédia)",   # ← добавлено
    re.IGNORECASE,
)
_ALLOWED_SINGLE = {"a", "i", "я", "в", "к", "с", "у", "о"}


def is_good_token(t: str) -> bool:
    if not t:
        return False
    t = t.strip()
    if not t:
        return False
    if _BAD_PREFIX.match(t):
        return False
    if t.isdigit():
        return False
    if len(t) < 2 and t.lower() not in _ALLOWED_SINGLE:
        return False
    return True


class FrequencyDictionary:
    def __init__(self, lang: str, path: str):
        self.lang = lang
        self.path = path
        self.data: Counter = Counter()
        self.load()

    def load(self):
        if not os.path.exists(self.path):
            return
        if os.path.getsize(self.path) == 0:
            return
        try:
            with open(self.path, "r", encoding="utf-8") as f:
                raw = json.load(f)
            if isinstance(raw, dict):
                self.data = Counter(
                    {w: c for w, c in raw.items() if is_good_token(w)}
                )
        except (json.JSONDecodeError, OSError) as e:
            print(f"[warn] Не удалось прочитать {self.path}: {e}")
            self.data = Counter()

    def save(self):
        os.makedirs(os.path.dirname(self.path) or ".", exist_ok=True)
        with open(self.path, "w", encoding="utf-8") as f:
            json.dump(self.data, f, ensure_ascii=False, indent=0)

    def total_words(self) -> int:
        return sum(self.data.values())

    def unique_words(self) -> int:
        return len(self.data)

    def sorted_alphabet(self, reverse=False):
        return sorted(self.data.items(), key=lambda x: x[0], reverse=reverse)

    def sorted_by_freq(self, reverse=False):
        if reverse:
            return sorted(self.data.items(), key=lambda x: (-x[1], x[0]))
        return sorted(self.data.items(), key=lambda x: (x[1], x[0]))

    def search_prefix(self, prefix: str):
        prefix = prefix.lower()
        return sorted(
            [(w, c) for w, c in self.data.items() if w.startswith(prefix)],
            key=lambda x: (-x[1], x[0]),
        )

    def fix_word(self, old: str, new: str) -> bool:
        old, new = old.lower(), new.lower()
        if old not in self.data:
            return False
        freq = self.data.pop(old)
        self.data[new] += freq
        self.save()
        return True

    def delete_word(self, word: str) -> bool:
        word = word.lower()
        if word in self.data:
            del self.data[word]
            self.save()
            return True
        return False

    def add_word(self, word: str):
        word = word.lower()
        if word not in self.data:
            self.data[word] = 0
            self.save()

    def add_text(self, text: str, tokenizer):
        tokens = tokenizer(text, self.lang)
        tokens = [t for t in tokens if is_good_token(t)]
        self.data.update(tokens)
        self.save()
        return len(tokens)

    def add_file(self, filepath: str, tokenizer):
        with open(filepath, "r", encoding="utf-8") as f:
            return self.add_text(f.read(), tokenizer)

    def rebuild_from_corpus(self, corpus_path: str, tokenizer):
        if not os.path.exists(corpus_path):
            return False
        with open(corpus_path, "r", encoding="utf-8") as f:
            text = f.read()
        self.data.clear()
        tokens = tokenizer(text, self.lang)
        self.data.update(t for t in tokens if is_good_token(t))
        self.save()
        return True