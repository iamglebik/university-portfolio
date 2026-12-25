# app.py
import os
import json
from flask import Flask, jsonify, request, render_template

from vectors import build_all, build_lang, save, build_examples, load_tokens

app = Flask(__name__)

HERE = os.path.dirname(os.path.abspath(__file__))
DATA = os.path.join(HERE, "data")

LANGS = {"ru": "Русский", "en": "Английский"}

_cache = {}


def _load(lang):
    if lang not in LANGS:
        return None
    if lang in _cache:
        return _cache[lang]
    path = os.path.join(DATA, f"{lang}_models.json")
    if not os.path.exists(path):
        return None
    with open(path, encoding="utf-8") as f:
        _cache[lang] = json.load(f)
    return _cache[lang]


@app.route("/")
def index():
    return render_template("index.html", langs=LANGS)


@app.route("/api/summary")
def api_summary():
    langs = {}
    for lang in LANGS:
        d = _load(lang)
        if d:
            langs[lang] = d
    return jsonify({"langs": langs})


@app.route("/api/examples")
def api_examples():
    path = os.path.join(DATA, "examples.json")
    if not os.path.exists(path):
        return jsonify({"langs": {}})
    with open(path, encoding="utf-8") as f:
        return jsonify(json.load(f))


@app.route("/api/<lang>/models")
def api_models(lang):
    d = _load(lang)
    if not d:
        return jsonify({"error": "not built"}), 404
    return jsonify(d)


@app.route("/api/<lang>/tokens/<int:n>")
def api_tokens(lang, n):
    if n not in (1, 2):
        return jsonify({"error": "n must be 1 or 2"}), 400
    if lang not in LANGS:
        return jsonify({"error": "unknown language"}), 404
    mode = request.args.get("mode", "lemma")
    try:
        toks = load_tokens(lang, n, mode)
    except Exception as e:
        return jsonify({"error": str(e)}), 400
    limit = min(int(request.args.get("limit", 100)), 5000)
    return jsonify({
        "total": len(toks),
        "unique": len(set(toks)),
        "items": toks[:limit],
    })


@app.route("/api/prepare/<lang>", methods=["POST"])
def api_prepare(lang):
    if lang not in LANGS:
        return jsonify({"error": "unknown language"}), 404
    try:
        from text_picker import prepare
        info = prepare(lang)
        return jsonify({"ok": True, **info})
    except Exception as e:
        return jsonify({"error": str(e)}), 500


@app.route("/api/build", methods=["POST"])
def api_build():
    try:
        _cache.clear()
        data = build_all()
        try:
            build_examples()
        except Exception:
            pass
        return jsonify({"ok": True, "summary": data})
    except Exception as e:
        return jsonify({"error": str(e)}), 500


@app.route("/api/build/<lang>", methods=["POST"])
def api_build_lang(lang):
    if lang not in LANGS:
        return jsonify({"error": "unknown language"}), 404
    try:
        _cache.pop(lang, None)
        d = build_lang(lang)
        save(lang, d)
        try:
            build_examples()
        except Exception:
            pass
        return jsonify({"ok": True, "data": d})
    except Exception as e:
        return jsonify({"error": str(e)}), 500


if __name__ == "__main__":
    os.makedirs(DATA, exist_ok=True)
    app.run(debug=True, host="127.0.0.1", port=5001)