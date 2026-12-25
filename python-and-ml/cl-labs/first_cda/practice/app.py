import os
from flask import Flask, jsonify, request, render_template

from dictionary import FrequencyDictionary, is_good_token
from tokenizer import tokenize_and_lemmatize
from corpus_builder import DATA_DIR, build_corpus, build_dictionary

app = Flask(__name__)

LANGS = {
    "ru": "Русский",
    "en": "Английский",
    "fr": "Французский",
}

# Ключ кэша — (lang, lemmatized), чтобы держать оба словаря в памяти
_cache: dict[tuple[str, bool], FrequencyDictionary] = {}


def get_dict(lang: str, lemmatized: bool = True) -> FrequencyDictionary | None:
    if lang not in LANGS:
        return None
    key = (lang, lemmatized)
    if key not in _cache:
        suffix = "_dict.json" if lemmatized else "_dict_raw.json"
        path = os.path.join(DATA_DIR, f"{lang}{suffix}")
        _cache[key] = FrequencyDictionary(lang, path)
    return _cache[key]


def _lemma_flag() -> bool:
    """Читает ?lemmatized=1|0 из запроса. По умолчанию — True."""
    return request.args.get("lemmatized", "1") == "1"


def _lemma_flag_json() -> bool:
    """То же самое, но для POST с JSON-телом."""
    data = request.get_json(silent=True) or {}
    return bool(data.get("lemmatized", True))


@app.route("/")
def index():
    return render_template("index.html", langs=LANGS)


@app.route("/api/stats/<lang>")
def api_stats(lang):
    lemmatized = _lemma_flag()
    d = get_dict(lang, lemmatized)
    if not d:
        return jsonify({"error": "unknown language"}), 404
    name = LANGS[lang] + ("" if lemmatized else " (без лемматизации)")
    return jsonify({
        "lang": lang,
        "name": name,
        "unique": d.unique_words(),
        "total": d.total_words(),
        "lemmatized": lemmatized,
    })


@app.route("/api/words/<lang>")
def api_words(lang):
    lemmatized = _lemma_flag()
    d = get_dict(lang, lemmatized)
    if not d:
        return jsonify({"error": "unknown language"}), 404

    sort = request.args.get("sort", "freq")
    order = request.args.get("order", "desc")
    prefix = request.args.get("prefix", "").strip().lower()
    try:
        limit = max(0, min(int(request.args.get("limit", 500)), 10000))
        offset = max(0, int(request.args.get("offset", 0)))
    except ValueError:
        return jsonify({"error": "bad limit/offset"}), 400

    reverse = (order == "desc")

    if prefix:
        items = d.search_prefix(prefix)
        if order == "asc":
            items = list(reversed(items))
    elif sort == "alpha":
        items = d.sorted_alphabet(reverse=reverse)
    else:
        items = d.sorted_by_freq(reverse=reverse)

    total = len(items)
    page = items[offset: offset + limit]

    return jsonify({
        "total": total,
        "offset": offset,
        "limit": limit,
        "items": [{"word": w, "freq": c} for w, c in page],
    })

@app.route("/api/fix/<lang>", methods=["POST"])
def api_fix(lang):
    lemmatized = _lemma_flag_json()
    d = get_dict(lang, lemmatized)
    if not d:
        return jsonify({"error": "unknown language"}), 404
    data = request.get_json(force=True)
    old = (data.get("old") or "").strip()
    new = (data.get("new") or "").strip()
    if not old or not new:
        return jsonify({"error": "empty input"}), 400
    ok = d.fix_word(old, new)
    return jsonify({"ok": ok})


@app.route("/api/delete/<lang>", methods=["POST"])
def api_delete(lang):
    lemmatized = _lemma_flag_json()
    d = get_dict(lang, lemmatized)
    if not d:
        return jsonify({"error": "unknown language"}), 404
    data = request.get_json(force=True)
    word = (data.get("word") or "").strip()
    if not word:
        return jsonify({"error": "empty input"}), 400
    ok = d.delete_word(word)
    return jsonify({"ok": ok})


@app.route("/api/add/<lang>", methods=["POST"])
def api_add(lang):
    lemmatized = _lemma_flag_json()
    d = get_dict(lang, lemmatized)
    if not d:
        return jsonify({"error": "unknown language"}), 404
    data = request.get_json(force=True)
    word = (data.get("word") or "").strip()
    if not word:
        return jsonify({"error": "empty input"}), 400
    d.add_word(word)
    return jsonify({"ok": True})


@app.route("/api/upload/<lang>", methods=["POST"])
def api_upload(lang):
    lemmatized = request.form.get("lemmatized", "1") == "1"
    d = get_dict(lang, lemmatized)
    if not d:
        return jsonify({"error": "unknown language"}), 404
    if "file" not in request.files:
        return jsonify({"error": "no file"}), 400
    f = request.files["file"]
    text = f.read().decode("utf-8", errors="ignore")

    if lemmatized:
        tokens = tokenize_and_lemmatize(text, lang, remove_stopwords=False)
    else:
        from tokenizer import tokenize
        tokens = tokenize(text, lang=lang, remove_stopwords=False)

    tokens = [t for t in tokens if is_good_token(t)]   # ← добавить
    d.data.update(tokens)
    d.save()

    return jsonify({"ok": True, "added": len(tokens), "filename": f.filename})

@app.route("/api/build/<lang>", methods=["POST"])
def api_build(lang):
    if lang not in LANGS:
        return jsonify({"error": "unknown language"}), 404
    try:
        build_corpus(lang, target_words=5_000_000)
        build_dictionary(lang, lemmatize=True)
        build_dictionary(lang, lemmatize=False)
        _cache.pop((lang, True), None)
        _cache.pop((lang, False), None)
        d = get_dict(lang, True)
        return jsonify({
            "ok": True,
            "unique": d.unique_words(),
            "total": d.total_words(),
        })
    except Exception as e:
        return jsonify({"error": str(e)}), 500


@app.route("/api/rebuild/<lang>", methods=["POST"])
def api_rebuild(lang):
    if lang not in LANGS:
        return jsonify({"error": "unknown language"}), 404
    corpus_path = os.path.join(DATA_DIR, f"{lang}.txt")
    if not os.path.exists(corpus_path):
        return jsonify({"error": "corpus not found"}), 404
    try:
        build_dictionary(lang, lemmatize=True)
        build_dictionary(lang, lemmatize=False)
        _cache.pop((lang, True), None)
        _cache.pop((lang, False), None)
        d = get_dict(lang, True)
        return jsonify({
            "ok": True,
            "unique": d.unique_words(),
            "total": d.total_words(),
        })
    except Exception as e:
        return jsonify({"error": str(e)}), 500


if __name__ == "__main__":
    os.makedirs(DATA_DIR, exist_ok=True)
    app.run(debug=True, host="127.0.0.1", port=5000)