"""Інтерфейс командного рядка для обробки поїздок автопарку."""

from __future__ import annotations

import argparse
import sys
from pathlib import Path

from .analysis import DEFAULT_THRESHOLD, make_summary
from .errors import DataError
from .loader import load_records
from .reporting import format_report, write_report


def _reconfigure_streams() -> None:
    """Налаштовує UTF-8 для стандартних потоків виводу у Windows."""
    for stream in (sys.stdout, sys.stderr):
        try:
            stream.reconfigure(encoding="utf-8")
        except (AttributeError, ValueError):
            pass


def build_parser() -> argparse.ArgumentParser:
    """Створює парсер аргументів CLI."""
    parser = argparse.ArgumentParser(
        prog="kzp-report",
        description="Обробка CSV-даних автопарку та формування звіту (Варіант №7)",
    )
    parser.add_argument("input_csv", type=Path, help="Шлях до вхідного CSV-файлу")
    parser.add_argument("output_report", type=Path, help="Шлях до вихідного текстового звіту")
    parser.add_argument(
        "--threshold",
        type=float,
        default=DEFAULT_THRESHOLD,
        help=f"Поріг дистанції для відбору поїздок (типово {DEFAULT_THRESHOLD})",
    )
    return parser


def main(argv: list[str] | None = None) -> int:
    """Точка входу CLI: повертає 0 при успіху або 2 при помилці даних/файлу."""
    _reconfigure_streams()
    parser = build_parser()
    args = parser.parse_args(argv)
    try:
        records = load_records(args.input_csv)
        summary = make_summary(records, threshold=args.threshold)
        report_text = format_report(summary)
        write_report(args.output_report, report_text)
    except DataError as error:
        print(f"Помилка даних: {error}", file=sys.stderr)
        return 2
    print(report_text, end="")
    print(f"Звіт збережено: {args.output_report}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
