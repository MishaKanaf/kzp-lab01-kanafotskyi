# КЗП — Лабораторна робота №6 (Варіант 7: «Автопарк»)

Модульний Python-застосунок (`kzp-fleet-report` v6.0.0) для читання, валідації та аналізу поїздок автопарку з UTF-8 CSV, побудови детермінованого текстового звіту та потокової обробки великих CSV-файлів.

## Швидкий старт
```powershell
python -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install -e ".[dev]"
python -m pytest -v
ruff check
ruff format --check
python -m kzp_lab06.cli data/input.csv reports/summary.txt
python -m kzp_lab06.benchmark