from corpus_builder import build_dictionary

if __name__ == "__main__":
    for lang in ("ru", "en", "fr"):
        build_dictionary(lang)