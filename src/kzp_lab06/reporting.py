"""Формування та збереження детермінованого текстового звіту автопарку."""

from __future__ import annotations

from collections.abc import Sequence
from pathlib import Path

from .analysis import DEFAULT_THRESHOLD, make_summary
from .models import DetailedTripProtocol


def _escape_inline(text: str) -> str:
    """Замінює перенесення рядка всередині назви на видимий маркер \\n."""
    return text.replace("\n", "\\n")


def format_report(summary: dict[str, object]) -> str:
    """Форматує словник підсумків у стабільний текстовий звіт."""
    lines = [
        "ЗВІТ АВТОПАРКУ",
        "Лабораторна робота №6. Варіант №7",
        f"Кількість записів: {summary['total_records']}",
        f"Кількість унікальних водіїв: {summary['unique_drivers_count']}",
        f"Загальна дистанція: {float(summary['total_distance']):.2f} км",
        f"Загальна витрата пального: {float(summary['total_fuel']):.2f} л",
        "",
        "СУМАРНА ДИСТАНЦІЯ ЗА АВТОМОБІЛЯМИ",
    ]
    by_vehicle = summary["distance_by_vehicle"]
    if isinstance(by_vehicle, dict) and by_vehicle:
        for vehicle, km in sorted(by_vehicle.items()):
            lines.append(f"{_escape_inline(str(vehicle))}: {float(km):.2f} км")
    else:
        lines.append("Немає даних")

    lines.extend(["", "УНІКАЛЬНІ ВОДІЇ"])
    drivers = summary["unique_drivers"]
    if isinstance(drivers, list) and drivers:
        for driver in drivers:
            lines.append(_escape_inline(str(driver)))
    else:
        lines.append("Немає даних")

    lines.extend(
        [
            "",
            f"ВІДБІР ЗАПИСІВ: kilometers > {float(summary['threshold']):.2f}",
            f"Кількість відібраних записів: {summary['selected_count']}",
            f"Сумарна дистанція відібраних: {float(summary['selected_distance']):.2f} км",
            f"Витрата пального відібраних: {float(summary['selected_fuel']):.2f} л",
        ]
    )
    return "\n".join(lines) + "\n"


def write_report(path: Path, text: str) -> None:
    """Створює цільовий каталог і записує звіт у UTF-8 через with."""
    try:
        path.parent.mkdir(parents=True, exist_ok=True)
        with path.open("w", encoding="utf-8", newline="\n") as target:
            target.write(text)
    except OSError as error:
        from .errors import DataError

        raise DataError(f"Не вдалося записати файл звіту: {path}") from error


def format_object_report(
    trips: Sequence[DetailedTripProtocol],
    threshold: float = DEFAULT_THRESHOLD,
) -> str:
    """Format deterministic fleet report from Trip objects via DetailedTripProtocol."""
    records_view: list[dict[str, object]] = [
        {
            "vehicle": trip.vehicle,
            "driver": trip.driver,
            "date": trip.date,
            "kilometers": trip.kilometers,
            "fuel_liters": trip.fuel_need(),
        }
        for trip in trips
    ]
    summary = make_summary(records_view, threshold=threshold)
    return format_report(summary)
