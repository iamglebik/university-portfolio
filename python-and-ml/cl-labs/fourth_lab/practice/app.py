import os
from flask import Flask, jsonify, render_template, request

from sentiment_engine import DATA_DIR, build_and_save, load_summary

app = Flask(__name__)


@app.route("/")
def index():
    return render_template("index.html")


@app.route("/api/summary")
def api_summary():
    try:
        data = load_summary()
        return jsonify({"summary": data})
    except Exception as e:
        return jsonify({"error": str(e)}), 500


@app.route("/api/rebuild", methods=["POST"])
def api_rebuild():
    try:
        payload = request.get_json(silent=True) or {}
        extra_test = (payload.get("extra_test") or "").strip()
        tests = None
        if extra_test:
            base = load_summary().get("test_raw") or [
                "Отличный курс, очень понравился разбор задач",
                "Ужасный материал и плохой разбор тем",
            ]
            tests = list(dict.fromkeys(base + [extra_test]))
        data = build_and_save(custom_tests=tests)
        return jsonify({"ok": True, "summary": data})
    except Exception as e:
        return jsonify({"error": str(e)}), 500


if __name__ == "__main__":
    os.makedirs(DATA_DIR, exist_ok=True)
    app.run(debug=True, host="127.0.0.1", port=5003)