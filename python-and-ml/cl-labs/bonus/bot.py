"""Telegram-бот (и консольный режим) «Староста группы» в красном оформлении.

Запуск Telegram-бота (10 баллов):
    python bot.py

Запуск консольного режима для локальной проверки:
    python bot.py --console
"""

from __future__ import annotations

import argparse
import logging
import os
import re
import sys
from pathlib import Path

import telebot
from telebot.types import BotCommand, Message, ReplyKeyboardRemove

from rules import HELP_TEXT, START_TEXT, generate_reply, normalize_text

BASE_DIR = Path(__file__).resolve().parent
LOG_FILE = BASE_DIR / "bot.log"
ENV_FILE = BASE_DIR / ".env"
EXIT_COMMANDS = {"выход", "exit"}

# ANSI-цвета для красного консольного интерфейса старосты
RED = "\033[91m"
DARK_RED = "\033[31m"
GOLD = "\033[93m"
WHITE = "\033[97m"
BOLD = "\033[1m"
RESET = "\033[0m"


def setup_logging() -> logging.Logger:
    """Настраивает базовое логирование в консоль и файл bot.log."""
    logger = logging.getLogger("bonus_bot")
    if logger.handlers:
        return logger

    logger.setLevel(logging.INFO)
    formatter = logging.Formatter(
        fmt="%(asctime)s [%(levelname)s] %(message)s",
        datefmt="%Y-%m-%d %H:%M:%S",
    )

    console_handler = logging.StreamHandler(sys.stdout)
    console_handler.setFormatter(formatter)

    file_handler = logging.FileHandler(LOG_FILE, encoding="utf-8")
    file_handler.setFormatter(formatter)

    logger.addHandler(console_handler)
    logger.addHandler(file_handler)
    return logger


def load_token() -> str:
    """Читает токен из переменной окружения TELEGRAM_BOT_TOKEN или файла .env."""
    token = os.environ.get("TELEGRAM_BOT_TOKEN", "").strip()
    if token:
        return token

    if ENV_FILE.exists():
        for raw_line in ENV_FILE.read_text(encoding="utf-8").splitlines():
            line = raw_line.strip()
            if not line or line.startswith("#") or "=" not in line:
                continue
            key, value = line.split("=", 1)
            if key.strip() == "TELEGRAM_BOT_TOKEN":
                token = value.strip().strip('"').strip("'")
                if token:
                    return token

    return ""


def strip_html(text: str) -> str:
    """Убирает простые HTML-теги для аккуратного вывода в консоль."""
    return re.sub(r"</?(?:b|i|code)>", "", text)


def create_telegram_bot(token: str, logger: logging.Logger) -> telebot.TeleBot:
    """Создаёт и настраивает экземпляр Telegram-бота."""
    bot = telebot.TeleBot(token, parse_mode="HTML")

    try:
        bot.set_my_commands(
            [
                BotCommand("start", "🔴 Приветствие старосты"),
                BotCommand("help", "📋 Памятка и список команд"),
            ]
        )
    except Exception:
        logger.warning("Не удалось обновить меню команд Telegram (будет использовано текущее).")

    @bot.message_handler(commands=["start"])
    def handle_start(message: Message) -> None:
        user = message.from_user
        username = user.username if user and user.username else "unknown"
        logger.info("Команда /start от user_id=%s (@%s)", message.chat.id, username)
        try:
            bot.reply_to(message, START_TEXT, reply_markup=ReplyKeyboardRemove())
        except Exception:
            logger.exception("Ошибка при отправке ответа на /start")

    @bot.message_handler(commands=["help"])
    def handle_help(message: Message) -> None:
        user = message.from_user
        username = user.username if user and user.username else "unknown"
        logger.info("Команда /help от user_id=%s (@%s)", message.chat.id, username)
        try:
            bot.reply_to(message, HELP_TEXT, reply_markup=ReplyKeyboardRemove())
        except Exception:
            logger.exception("Ошибка при отправке ответа на /help")

    @bot.message_handler(content_types=["text"])
    def handle_text(message: Message) -> None:
        user = message.from_user
        username = user.username if user and user.username else "unknown"
        incoming = message.text or ""
        logger.info(
            "Входящее сообщение от user_id=%s (@%s): %r",
            message.chat.id,
            username,
            incoming,
        )
        try:
            reply = generate_reply(incoming)
            bot.reply_to(message, reply)
        except Exception:
            logger.exception("Ошибка при обработке текстового сообщения")
            try:
                bot.reply_to(
                    message,
                    "❗️ Произошла внутренняя ошибка при обработке сообщения. Попробуй ещё раз.",
                )
            except Exception:
                logger.exception("Не удалось отправить сообщение об ошибке пользователю")

    @bot.message_handler(
        content_types=[
            "audio",
            "document",
            "photo",
            "sticker",
            "video",
            "video_note",
            "voice",
            "location",
            "contact",
        ]
    )
    def handle_non_text(message: Message) -> None:
        logger.info(
            "Нетекстовое сообщение (%s) от user_id=%s",
            message.content_type,
            message.chat.id,
        )
        try:
            bot.reply_to(
                message,
                "🔴 Картинки и стикеры вместо справки не принимаются! Напиши текст или <code>/help</code>.",
            )
        except Exception:
            logger.exception("Ошибка при ответе на нетекстовое сообщение")

    return bot


def _enable_windows_ansi() -> None:
    """Включает поддержку ANSI-цветов в консоли Windows."""
    if os.name == "nt":
        os.system("")


def run_console_bot(logger: logging.Logger) -> None:
    """Консольный режим диалога в красном оформлении старосты."""
    _enable_windows_ansi()
    logger.info("Запуск чат-бота в консольном режиме.")

    border = f"{RED}{BOLD}╔══════════════════════════════════════════════════════════╗{RESET}"
    bottom = f"{RED}{BOLD}╚══════════════════════════════════════════════════════════╝{RESET}"
    print(border)
    print(f"{RED}{BOLD}║{WHITE}   🔴❗️   БОТ-СТАРОСТА ГРУППЫ  (RED EDITION)   ❗️🔴     {RED}{BOLD}║{RESET}")
    print(bottom)
    print(f"{WHITE}{strip_html(START_TEXT)}{RESET}")
    print(f"{GOLD}Для завершения работы введите «выход» или «exit».{RESET}\n")

    while True:
        try:
            user_input = input(f"{RED}{BOLD}Студент:{RESET} ")
        except (EOFError, KeyboardInterrupt):
            print(f"\n{RED}{BOLD}Староста 🔴:{RESET} До свидания! Не проспи завтрашнюю пару!")
            logger.info("Консольный режим завершён пользователем.")
            break

        logger.info("Входящее сообщение (console): %r", user_input)
        cleaned = normalize_text(user_input).lower()
        if cleaned in EXIT_COMMANDS:
            print(f"{RED}{BOLD}Староста 🔴:{RESET} {WHITE}Журнал закрыт. Завтра жду на лекции!{RESET}")
            logger.info("Выход из консольного режима по команде %r.", cleaned)
            break

        reply = strip_html(generate_reply(user_input))
        print(f"{DARK_RED}{BOLD}Староста 🔴:{RESET} {WHITE}{reply}{RESET}\n")


def main() -> int:
    parser = argparse.ArgumentParser(description="Бот-староста группы (Telegram / Console)")
    parser.add_argument(
        "--console",
        action="store_true",
        help="Запустить в консольном режиме вместо Telegram",
    )
    args = parser.parse_args()

    logger = setup_logging()

    if args.console:
        run_console_bot(logger)
        return 0

    token = load_token()
    if not token:
        logger.error(
            "Не найден TELEGRAM_BOT_TOKEN. Укажите токен в D:\\Important\\Labs\\CL_labs\\bonus\\.env "
            "или в переменной окружения TELEGRAM_BOT_TOKEN."
        )
        print(
            "\n[!] Токен Telegram-бота не найден.\n"
            "1. Создайте бота у @BotFather в Telegram и получите токен.\n"
            "2. Создайте файл .env рядом с bot.py (можно скопировать .env.example) "
            "и впишите:\n"
            "   TELEGRAM_BOT_TOKEN=ваш_токен\n"
            "3. Запустите снова: python bot.py\n"
            "Либо запустите консольную версию для проверки: python bot.py --console"
        )
        return 1

    bot = create_telegram_bot(token, logger)
    logger.info("Бот-староста Telegram запущен и ожидает сообщения...")
    try:
        bot.infinity_polling(timeout=20, long_polling_timeout=20)
    except KeyboardInterrupt:
        logger.info("Telegram-бот остановлен вручную (Ctrl+C).")
    except Exception:
        logger.exception("Критическая ошибка в работе Telegram-бота")
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
