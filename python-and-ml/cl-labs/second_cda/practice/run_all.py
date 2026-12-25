# -*- coding: utf-8 -*-
"""Запускает всё по порядку."""
import os
import sys
import subprocess

HERE = os.path.dirname(os.path.abspath(__file__))
STEPS = ["prepare_segments.py", "zipf.py", "zipf_empirical.py", "jouyaux.py"]


def run(script: str):
    print(f"\n{'=' * 70}\n>>> {script}\n{'=' * 70}")
    r = subprocess.run([sys.executable, os.path.join(HERE, script)], cwd=HERE)
    if r.returncode != 0:
        print(f"[!] {script} завершился с кодом {r.returncode}")


if __name__ == "__main__":
    for s in STEPS:
        run(s)
    print("\nГотово. Результаты в:", os.path.join(HERE, "out"))