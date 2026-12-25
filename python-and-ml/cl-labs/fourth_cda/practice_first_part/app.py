import os
from flask import Flask, jsonify, render_template, request

from embeddings_engine import (
    DATA_DIR,
    build_all,
    load_prep_info,
    load_summary,
    load_tokens,
    preprocess_text,
    query_ncry_word,
)

app = Flask(__name__)


@app.route("/")
def index():
    return render_template("index.html")


@app.route("/api/summary")
def api_summary():
    return jsonify({
        "summary": load_summary(),
        "prep": load_prep_info(),
    })


@app.route("/api/preprocess", methods=["POST"])
def api_preprocess():
    try:
        force = bool((request.get_json(silent=True) or {}).get("force", False))
        info = preprocess_text(force=force)
        return jsonify({"ok": True, "prep": info})
    except Exception as e:
        return jsonify({"error": str(e)}), 500


@app.route("/api/build", methods=["POST"])
def api_build():
    try:
        force = bool((request.get_json(silent=True) or {}).get("force", False))
        data = build_all(force_retrain=force)
        return jsonify({"ok": True, "summary": data})
    except Exception as e:
        return jsonify({"error": str(e)}), 500


@app.route("/api/tokens")
def api_tokens():
    limit = min(int(request.args.get("limit", 200)), 5000)
    try:
        return jsonify(load_tokens(limit=limit))
    except Exception as e:
        return jsonify({"error": str(e)}), 400


@app.route("/api/ncry/query")
def api_ncry_query():
    word = request.args.get("word", "").strip()
    if not word:
        return jsonify({"error": "Укажите слово с POS-тегом, например: студент_NOUN"}), 400
    try:
        return jsonify(query_ncry_word(word, topn=10))
    except Exception as e:
        return jsonify({"error": str(e)}), 500


if __name__ == "__main__":
    os.makedirs(DATA_DIR, exist_ok=True)
    app.run(debug=False, host="127.0.0.1", port=5002)