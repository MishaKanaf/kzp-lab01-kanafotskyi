# Звіт до лабораторної роботи №6 (Варіант 7: Автопарк)

- Пакет: kzp-fleet-report (6.0.0), Python 3.12.10 (requires-python >= 3.11).
- Модулі: errors.py (DataError), loader.py (csv.DictReader, iter_records, load_records), analysis.py (filter_above_threshold, distance_by_vehicle, unique_drivers, summarize), reporting.py (format_report, write_report), cli.py (коди 0 та 2), streaming.py, benchmark.py.
- Перевірка: pytest, ruff check, ruff format --check, збірка wheel через python -m build та GitHub Actions CI.
