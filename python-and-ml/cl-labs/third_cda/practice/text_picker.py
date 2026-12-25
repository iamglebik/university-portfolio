import os, re, sys

HERE = os.path.dirname(os.path.abspath(__file__))
FIRST_DIR = os.path.abspath(os.path.join(HERE, "..", "..", "first_cda", "practice"))
if not os.path.isdir(FIRST_DIR):
    FIRST_DIR = r"D:\Important\Labs\CL_labs\first_cda\practice"

sys.path.insert(0, FIRST_DIR)
from corpus_builder import DATA_DIR  # first_cda\practice\data

TEXTS_DIR = os.path.join(HERE, "texts")
os.makedirs(TEXTS_DIR, exist_ok=True)

_MARK = re.compile(r"<<<(SOURCE|END):\w+>>>")


def prepare(lang: str) -> dict:
    """Режет data/<lang>.txt пополам по границе слова. Возвращает пути и размеры."""
    src = os.path.join(DATA_DIR, f"{lang}.txt")
    if not os.path.exists(src):
        raise FileNotFoundError(f"Нет корпуса {src} — собери РГР1.")

    with open(src, encoding="utf-8") as f:
        text = _MARK.sub(" ", f.read())

    half = len(text) // 2
    while half < len(text) and text[half] != " ":
        half += 1

    p1 = os.path.join(TEXTS_DIR, f"{lang}_text1.txt")
    p2 = os.path.join(TEXTS_DIR, f"{lang}_text2.txt")
    with open(p1, "w", encoding="utf-8") as f:
        f.write(text[:half])
    with open(p2, "w", encoding="utf-8") as f:
        f.write(text[half:])

    return {
        "lang": lang,
        "text1": {"path": p1, "chars": len(text[:half])},
        "text2": {"path": p2, "chars": len(text[half:])},
    }


if __name__ == "__main__":
    for lang in ("ru", "en"):
        info = prepare(lang)
        print(info)