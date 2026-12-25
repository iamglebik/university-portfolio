import json
import re
from pathlib import Path

import nltk
from nltk.corpus import stopwords
import pymorphy3
from sklearn.feature_extraction.text import CountVectorizer, TfidfVectorizer
from sklearn.linear_model import LogisticRegression

HERE = Path(__file__).resolve().parent
DATA_DIR = HERE / "data"
SUMMARY_PATH = DATA_DIR / "lab4_summary.json"

# 50 уникальных отзывов об онлайн-курсах и образовательных платформах:
# 25 положительных (1) и 25 отрицательных (0)
# В части отзывов присутствуют повторы ключевых слов, чтобы TF отличался от One-Hot
TRAIN_REVIEWS: list[tuple[str, int]] = [
    # --- Положительные (1) — 25 отзывов ---
    ("Прекрасный курс, всё понятно объяснили и очень понравилось", 1),
    ("Отличные практики и отличный разбор задач, очень понравилось", 1),
    ("Хороший темп занятий и понятные конспекты, курс понравился", 1),
    ("Полезный и интересный курс, отличный преподаватель, отличный результат", 1),
    ("Сильный практикум, много живых примеров и чёткая структура", 1),
    ("Понравилась обратная связь от наставников, всё по делу", 1),
    ("Отличный старт для новичка, сложные темы разобраны просто и понятно", 1),
    ("Удобный личный кабинет и качественные видеоуроки, рекомендую", 1),
    ("Очень полезный модуль по практике, полезный разбор каждого шага", 1),
    ("Преподаватель прекрасно объясняет, смотреть одно удовольствие", 1),
    ("Классный курс, получил реальные навыки и уверенность в работе", 1),
    ("Задания интересные, разбор ошибок помогает быстро расти", 1),
    ("Отличная подача материала, без лишней воды и затянутости", 1),
    ("Понравились домашние работы и понравились подробные комментарии", 1),
    ("Хорошая программа курса, темы идут логично от простого к сложному", 1),
    ("Вдохновляющий курс, много полезных шпаргалок и полезных примеров", 1),
    ("Отличная поддержка в чате, отвечают быстро и по существу", 1),
    ("Курс превзошёл ожидания, очень понравился финальный проект", 1),
    ("Понятные объяснения и практические кейсы, всё понравилось", 1),
    ("Отличный баланс теории и практики, учиться было комфортно", 1),
    ("Очень понравился формат вебинаров и разбор реальных задач", 1),
    ("Качественный курс, получил много полезной информации за короткий срок", 1),
    ("Прекрасная команда и отличная организация обучения, спасибо", 1),
    ("Материал подан живо и доступно, курс действительно полезный", 1),
    ("Отличный курс, отличный формат и понятный разбор тем", 1),

    # --- Отрицательные (0) — 25 отзывов ---
    ("Ужасный курс, материал устаревший и ужасный звук на записи", 0),
    ("Слабая подача, поддержка ужасная и плохой разбор тем", 0),
    ("Плохой курс, много воды и плохой план обучения", 0),
    ("Ужасная проверка заданий, плохой контакт с менторами", 0),
    ("Скучные лекции, скучный рассказ и устаревшие слайды", 0),
    ("Очень слабый курс, за такие деньги ожидал большего", 0),
    ("Не понравился темп, всё скомкано и непонятно объяснено", 0),
    ("Плохая организация, ссылки битые и задания с ошибками", 0),
    ("Ужасный интерфейс платформы, ужасный плеер и постоянные сбои", 0),
    ("Мало практики, сплошная теория и устаревшие подходы", 0),
    ("Разочарован курсом, полезного материала почти нет", 0),
    ("Плохой разбор домашних заданий, плохие шаблонные ответы", 0),
    ("Скучный преподаватель, монотонно и тяжело дослушать до конца", 0),
    ("Ужасная техподдержка, на вопросы отвечают спустя несколько дней", 0),
    ("Курс слабый, слабые примеры и слабая проверка работ", 0),
    ("Не понравилось качество звука и оформления материалов", 0),
    ("Много пустой болтовни, практических задач крайне мало", 0),
    ("Плохой курс для начинающих, сразу бросают в сложные детали", 0),
    ("Устаревшие инструменты и плохой разбор ошибок, не рекомендую", 0),
    ("Слабая программа, половину тем уже знал из бесплатных статей", 0),
    ("Не понравилась проверка работ, баллы ставят будто наугад", 0),
    ("Тяжёлый и скучный курс, мотивация пропала после третьего урока", 0),
    ("Плохая структура уроков, сложно найти нужную информацию", 0),
    ("Ужасный опыт обучения, потратил время и деньги впустую", 0),
    ("Слабый финал курса, проектная часть совсем не продумана", 0),
]

# Тестовые отзывы с разным числом повторов ключевых слов:
# 1) Без повторов — One-Hot и TF совпадают по вектору и вероятности[cite: 19]
# 2) С повтором позитивных слов («отличный» x3, «понравился» x2) — TF даёт заметно выше P(1), чем One-Hot
# 3) С повтором негативных слов («ужасный» x3, «плохой» x2) — TF даёт заметно ниже P(1), чем One-Hot
# 4) Смешанный с усилением («курс понравился», но «ужасный» x2 и «скучный» x2) — TF меняет уверенность сильнее One-Hot
TEST_REVIEWS: list[str] = [
    "Отличный курс, очень понравился разбор задач",
    "Отличный курс, отличный преподаватель, отличный разбор, очень понравился и правда понравился",
    "Ужасный курс, ужасный материал, ужасный разбор, плохой темп и плохой звук",
    "Курс понравился, но ужасный монтаж, ужасный звук и скучный разбор, скучный формат",
]

_STOPWORDS: set[str] | None = None
_MORPH: pymorphy3.MorphAnalyzer | None = None


def _get_stopwords() -> set[str]:
    global _STOPWORDS
    if _STOPWORDS is None:
        try:
            _STOPWORDS = set(stopwords.words("russian"))
        except LookupError:
            nltk.download("stopwords", quiet=True)
            _STOPWORDS = set(stopwords.words("russian"))
    return _STOPWORDS


def _get_morph() -> pymorphy3.MorphAnalyzer:
    global _MORPH
    if _MORPH is None:
        _MORPH = pymorphy3.MorphAnalyzer()
    return _MORPH


def raw_tokenize(text: str) -> str:
    tokens = re.findall(r"[А-Яа-яЁё]+", text.lower())
    return " ".join(tokens)


def preprocess_text(text: str) -> str:
    stop_words = _get_stopwords()
    morph = _get_morph()
    tokens = re.findall(r"[А-Яа-яЁё]+", text.lower())
    lemmas = []
    for tok in tokens:
        if len(tok) < 2 or tok in stop_words:
            continue
        lemma = morph.parse(tok)[0].normal_form.lower()
        if len(lemma) >= 2 and lemma not in stop_words:
            lemmas.append(lemma)
    return " ".join(lemmas)


def _run_pipeline(
    texts: list[str], labels: list[int], test_texts: list[str], mode_label: str
) -> dict:
    vectorizers = {
        "onehot": CountVectorizer(binary=True),
        "tf": CountVectorizer(binary=False),
        "tfidf": TfidfVectorizer(),
    }

    methods_out = {}
    for key, vec in vectorizers.items():
        X_train = vec.fit_transform(texts)
        clf = LogisticRegression(random_state=42, max_iter=1000)
        clf.fit(X_train, labels)

        vocab = list(vec.get_feature_names_out())
        train_matrix = X_train.toarray().round(3).tolist()

        X_test = vec.transform(test_texts)
        preds = clf.predict(X_test).tolist()
        probs = clf.predict_proba(X_test).tolist()

        test_predictions = []
        for idx, phrase in enumerate(test_texts):
            vec_arr = X_test[idx].toarray()[0]
            active_tokens = [
                {"token": vocab[j], "weight": round(float(vec_arr[j]), 4)}
                for j in range(len(vocab))
                if vec_arr[j] > 0
            ]
            prob_neg = float(probs[idx][0])
            prob_pos = float(probs[idx][1])
            pred_label = int(preds[idx])
            test_predictions.append({
                "test_index": idx + 1,
                "raw_phrase": phrase,
                "processed_phrase": (
                    preprocess_text(phrase)
                    if mode_label == "preprocessed"
                    else raw_tokenize(phrase)
                ),
                "vector": [round(float(v), 4) for v in vec_arr],
                "active_tokens": active_tokens,
                "prediction": pred_label,
                "sentiment": "Положительный (1)" if pred_label == 1 else "Отрицательный (0)",
                "prob_pos": round(prob_pos * 100, 2),
                "prob_neg": round(prob_neg * 100, 2),
            })

        methods_out[key] = {
            "vocab_size": len(vocab),
            "vocab": vocab,
            "train_matrix": train_matrix,
            "test_predictions": test_predictions,
        }

    return {
        "mode": mode_label,
        "texts": texts,
        "methods": methods_out,
    }


def build_and_save(
    custom_train: list[tuple[str, int]] | None = None,
    custom_tests: list[str] | None = None,
) -> dict:
    DATA_DIR.mkdir(parents=True, exist_ok=True)
    train_pairs = custom_train if custom_train else TRAIN_REVIEWS
    test_list = custom_tests if custom_tests else TEST_REVIEWS

    raw_texts_list = [t for t, _ in train_pairs]
    labels = [y for _, y in train_pairs]

    raw_corpus_norm = [raw_tokenize(t) for t in raw_texts_list]
    prep_corpus_norm = [preprocess_text(t) for t in raw_texts_list]

    res_raw = _run_pipeline(raw_corpus_norm, labels, test_list, "raw")
    res_prep = _run_pipeline(prep_corpus_norm, labels, test_list, "preprocessed")

    corpus_items = [
        {
            "id": i + 1,
            "raw": raw_texts_list[i],
            "preprocessed": prep_corpus_norm[i],
            "label": labels[i],
            "sentiment": "Положительный (1)" if labels[i] == 1 else "Отрицательный (0)",
        }
        for i in range(len(raw_texts_list))
    ]

    summary = {
        "corpus_size": len(corpus_items),
        "positive_count": sum(1 for y in labels if y == 1),
        "negative_count": sum(1 for y in labels if y == 0),
        "test_count": len(test_list),
        "corpus": corpus_items,
        "test_raw": test_list,
        "without_preprocessing": res_raw,
        "with_preprocessing": res_prep,
    }

    SUMMARY_PATH.write_text(
        json.dumps(summary, ensure_ascii=False, indent=2), encoding="utf-8"
    )
    return summary


def load_summary() -> dict:
    if not SUMMARY_PATH.exists():
        return build_and_save()
    return json.loads(SUMMARY_PATH.read_text(encoding="utf-8"))