from datetime import date
from pathlib import Path

import pytest

from kzp_lab06.errors import DataError
from kzp_lab06.loader import load_records


def test_load_records_parses_valid_and_multiline_csv(tmp_path: Path) -> None:
    csv_file = tmp_path / "trips.csv"
    csv_file.write_text(
        "vehicle,driver,date,kilometers,fuel_liters\n"
        "Renault Master,Коваленко О. І.,2026-09-01,250.0,22.5\n"
        '"Iveco, ""спец""\nнічний",Козак Р. О.,2026-09-05,120.0,12.0\n',
        encoding="utf-8",
    )
    records = load_records(csv_file)
    assert len(records) == 2
    assert records[0]["date"] == date(2026, 9, 1)
    assert records[0]["kilometers"] == 250.0
    assert records[1]["vehicle"] == 'Iveco, "спец"\nнічний'


def test_load_records_header_only_returns_empty_list(tmp_path: Path) -> None:
    csv_file = tmp_path / "empty_rows.csv"
    csv_file.write_text("vehicle,driver,date,kilometers,fuel_liters\n", encoding="utf-8")
    assert load_records(csv_file) == []


@pytest.mark.parametrize(
    ("content", "expected_msg"),
    [
        ("", "порожній"),
        ("vehicle,driver,date,kilometers\nA,B,2026-09-01,10\n", "Некоректний заголовок"),
        (
            "vehicle,driver,date,kilometers,fuel_liters\n,B,2026-09-01,10,1\n",
            "Рядок 2: поле vehicle",
        ),
        ("vehicle,driver,date,kilometers,fuel_liters\nA,B,bad-date,10,1\n", "Рядок 2: поле date"),
        (
            "vehicle,driver,date,kilometers,fuel_liters\nA,B,2026-09-01,abc,1\n",
            "Рядок 2: поле kilometers",
        ),
        ("vehicle,driver,date,kilometers,fuel_liters\nA,B,2026-09-01,0,1\n", "більшим за 0"),
        (
            "vehicle,driver,date,kilometers,fuel_liters\nA,B,2026-09-01,10,-1\n",
            "не може бути від'ємним",
        ),
        ("vehicle,driver,date,kilometers,fuel_liters\nA,B,2026-09-01,nan,1\n", "скінченним числом"),
        ("vehicle,driver,date,kilometers,fuel_liters\nA,B,2026-09-01,inf,1\n", "скінченним числом"),
        (
            "vehicle,driver,date,kilometers,fuel_liters\nA,B,2026-09-01,10\n",
            "невідповідна кількість",
        ),
    ],
)
def test_load_records_rejects_invalid_data(tmp_path: Path, content: str, expected_msg: str) -> None:
    csv_file = tmp_path / "invalid.csv"
    csv_file.write_text(content, encoding="utf-8")
    with pytest.raises(DataError, match=expected_msg):
        load_records(csv_file)


def test_load_records_preserves_cause_for_missing_file(tmp_path: Path) -> None:
    missing = tmp_path / "missing.csv"
    with pytest.raises(DataError) as exc_info:
        load_records(missing)
    assert isinstance(exc_info.value.__cause__, OSError)
