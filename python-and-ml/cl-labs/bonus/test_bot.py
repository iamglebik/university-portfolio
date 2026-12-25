"""Юнит-тесты для логики ответов бота-старосты."""

from rules import (
    EMPTY_INPUT_TEXT,
    FALLBACK_TEXT,
    HELP_TEXT,
    STAROSTA_ADVICE,
    START_TEXT,
    generate_reply,
)


def test_commands() -> None:
    assert generate_reply("/start") == START_TEXT
    assert generate_reply("/help") == HELP_TEXT
    assert generate_reply("  /HELP  ") == HELP_TEXT


def test_keyword_replies() -> None:
    assert "Староста на связи" in generate_reply("привет")
    assert "Староста на связи" in generate_reply("  ПРИВЕТ, староста!!!  ")
    assert "Дела по графику" in generate_reply("как дела?")
    assert "Завтра жду на лекции" in generate_reply("до свидания!")
    assert "Пожалуйста!" in generate_reply("Спасибо большое")
    assert "Сейчас " in generate_reply("который час?")


def test_starosta_replies() -> None:
    assert "На лекции ходить нужно!!!" in generate_reply("меня не будет сегодня")
    assert "Энки сами себя не закроют" in generate_reply("📌 Отметь меня")
    assert "Расписание и дедлайны" in generate_reply("📚 Расписание / Лабы")
    assert generate_reply("📢 Совет старосты") in STAROSTA_ADVICE


def test_empty_and_unusual_strings() -> None:
    assert generate_reply("") == EMPTY_INPUT_TEXT
    assert generate_reply("    \n\t  ") == EMPTY_INPUT_TEXT
    assert generate_reply(None) == EMPTY_INPUT_TEXT
    assert generate_reply("🤖🔥???***///") == FALLBACK_TEXT
    assert generate_reply("а" * 2000) == FALLBACK_TEXT


def test_fallback_reply() -> None:
    assert generate_reply("расскажи про квантовую физику") == FALLBACK_TEXT
