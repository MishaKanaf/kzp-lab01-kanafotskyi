"""Читання, валідація та перетворення записів поїздок із CSV."""

from __future__ import annotations

import csv
import math
from collections.abc import Iterator
from datetime import date
from pathlib import Path

from .errors import DataError
from .models import CargoTrip, PassengerTrip, Trip

REQUIRED_FIELDS = {"vehicle", "driver", "date", "kilometers", "fuel_liters"}


def _parse_text(raw: str | None, field: str, row_number: int) -> str:
    """Перевіряє непорожнє текстове поле та нормалізує переноси рядків."""
    if raw is None:
        raise DataError(f"Рядок {row_number}: відсутнє значення поля {field}")
    cleaned = raw.replace("\r\n", "\n").replace("\r", "\n").strip()
    if not cleaned:
        raise DataError(f"Рядок {row_number}: поле {field} не може бути порожнім")
    return cleaned


def _parse_date(raw: str | None, row_number: int) -> date:
    """Перетворює текстову дату формату YYYY-MM-DD у datetime.date."""
    text = _parse_text(raw, "date", row_number)
    try:
        return date.fromisoformat(text)
    except ValueError as error:
        raise DataError(f"Рядок {row_number}: поле date має бути датою YYYY-MM-DD") from error


def _parse_number(
    raw: str | None,
    field: str,
    row_number: int,
    *,
    strictly_positive: bool = False,
) -> float:
    """Перетворює числовий рядок у скінченний float та перевіряє межі."""
    text = _parse_text(raw, field, row_number)
    try:
        value = float(text)
    except ValueError as error:
        raise DataError(f"Рядок {row_number}: поле {field} має бути числом") from error
    if not math.isfinite(value):
        raise DataError(f"Рядок {row_number}: поле {field} має бути скінченним числом")
    if strictly_positive and value <= 0:
        raise DataError(f"Рядок {row_number}: поле {field} має бути більшим за 0")
    if not strictly_positive and value < 0:
        raise DataError(f"Рядок {row_number}: поле {field} не може бути від'ємним")
    return value


def iter_records(path: Path) -> Iterator[dict[str, object]]:
    """Ліниво читає, перевіряє та повертає записи поїздок із UTF-8 CSV."""
    try:
        with path.open("r", encoding="utf-8", newline="") as source:
            reader = csv.DictReader(source, strict=True)
            if reader.fieldnames is None:
                raise DataError("CSV-файл порожній або не містить заголовка")
            cleaned_headers = [
                name.strip() if name is not None else "" for name in reader.fieldnames
            ]
            if (
                len(cleaned_headers) != len(REQUIRED_FIELDS)
                or set(cleaned_headers) != REQUIRED_FIELDS
            ):
                raise DataError(
                    "Некоректний заголовок CSV: очікуються стовпці "
                    "vehicle, driver, date, kilometers, fuel_liters"
                )
            reader.fieldnames = cleaned_headers

            try:
                for record_index, row in enumerate(reader, start=2):
                    if None in row or any(value is None for value in row.values()):
                        raise DataError(
                            f"Рядок {record_index}: невідповідна кількість полів у записі"
                        )
                    yield {
                        "vehicle": _parse_text(row["vehicle"], "vehicle", record_index),
                        "driver": _parse_text(row["driver"], "driver", record_index),
                        "date": _parse_date(row["date"], record_index),
                        "kilometers": _parse_number(
                            row["kilometers"], "kilometers", record_index, strictly_positive=True
                        ),
                        "fuel_liters": _parse_number(
                            row["fuel_liters"], "fuel_liters", record_index, strictly_positive=False
                        ),
                    }
            except csv.Error as error:
                raise DataError(f"Помилка синтаксису CSV у рядку {reader.line_num}") from error
    except UnicodeError as error:
        raise DataError(f"Помилка кодування UTF-8 у файлі: {path}") from error
    except OSError as error:
        raise DataError(f"Не вдалося прочитати файл: {path}") from error


def load_records(path: Path) -> list[dict[str, object]]:
    """Завантажує всі перевірені записи поїздок із CSV у список."""
    return list(iter_records(path))


_PASSENGER_PREFIXES: tuple[str, ...] = (
    "renault master",
    "ford transit",
    "mercedes sprinter",
    "volkswagen crafter",
)
_CARGO_PREFIXES: tuple[str, ...] = (
    "man tgx",
    "iveco daily",
    "volvo fh",
    "scania",
    "daf",
)


def create_trip(
    vehicle: str,
    driver: str,
    trip_date: object,
    kilometers: float,
    fuel_liters: float,
) -> Trip:
    """Create a domain Trip subtype instance based on vehicle class."""
    normalized_name = vehicle.casefold()
    if any(prefix in normalized_name for prefix in _PASSENGER_PREFIXES):
        return PassengerTrip(vehicle, driver, trip_date, kilometers, fuel_liters)  # type: ignore[arg-type]
    if any(prefix in normalized_name for prefix in _CARGO_PREFIXES):
        return CargoTrip(vehicle, driver, trip_date, kilometers, fuel_liters)  # type: ignore[arg-type]
    return Trip(vehicle, driver, trip_date, kilometers, fuel_liters)  # type: ignore[arg-type]


def iter_trips(path: Path | str):
    """Stream validated Trip subtype objects from CSV."""
    for row_number, record in enumerate(iter_records(path), start=1):
        try:
            yield create_trip(
                str(record["vehicle"]),
                str(record["driver"]),
                record["date"],
                float(record["kilometers"]),  # type: ignore[arg-type]
                float(record["fuel_liters"]),  # type: ignore[arg-type]
            )
        except ValueError as error:
            raise DataError(f"Row {row_number}: {error}") from error


def load_trips(path: Path | str) -> list[Trip]:
    """Load all trips from CSV into typed Trip objects."""
    return list(iter_trips(path))
