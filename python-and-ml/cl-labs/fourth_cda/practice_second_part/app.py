from flask import Flask, jsonify, render_template, request

from bert_engine import (
    DEFAULT_MODEL,
    load_dataset_info,
    load_summary,
    predict_text,
    train_bert_cls,
)

app = Flask(__name__)


@app.route("/")
def index():
    return render_template("index.html")


@app.route("/api/state")
def api_state():
    return jsonify({
        "dataset": load_dataset_info(),
        "summary": load_summary(),
        "default_model": DEFAULT_MODEL,
    })


@app.route("/api/train", methods=["POST"])
def api_train():
    body = request.get_json(silent=True) or {}
    try:
        summary = train_bert_cls(
            model_name=str(body.get("model_name", DEFAULT_MODEL)),
            max_length=int(body.get("max_length", 128)),
            lr=float(body.get("lr", 3e-5)),
            epochs=int(body.get("epochs", 4)),
            batch_size=int(body.get("batch_size", 4)),
            freeze_encoder=bool(body.get("freeze_encoder", False)),
        )
        return jsonify({"ok": True, "summary": summary})
    except Exception as e:
        return jsonify({"error": str(e)}), 500


@app.route("/api/predict", methods=["POST"])
def api_predict():
    body = request.get_json(silent=True) or {}
    text = str(body.get("text", "")).strip()
    if not text:
        return jsonify({"error": "Введите текст для классификации"}), 400
    try:
        return jsonify(predict_text(text))
    except Exception as e:
        return jsonify({"error": str(e)}), 500


if __name__ == "__main__":
    app.run(debug=False, host="127.0.0.1", port=5003)