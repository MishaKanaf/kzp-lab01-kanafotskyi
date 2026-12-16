"""Порівняння базового (in-memory) та потокового (streaming) аналізу CSV."""

from __future__ import annotations

from contextlib import closing
from itertools import islice
from pathlib import Path

from .analysis import DEFAULT_THRESHOLD, make_summary
from .loader import iter_records, load_records


def analyze_in_memory(
    path: Path,
    threshold: float = DEFAULT_THRESHOLD,
) -> dict[str, object]:
    """Завантажує весь CSV у пам'ять і виконує стандартний аналіз."""
    records = load_records(path)
    return make_summary(records, threshold=threshold)


def analyze_streaming(
    path: Path,
    threshold: float = DEFAULT_THRESHOLD,
    batch_size: int = 1024,
) -> dict[str, object]:
    """Потоково обробляє CSV порціями без завантаження всього файлу в пам'ять."""
    if batch_size <= 0:
        raise ValueError("Розмір порції batch_size має бути додатним")

    total_records = 0
    drivers: set[str] = set()
    by_vehicle: dict[str, float] = {}
    total_km = 0.0
    total_fuel_liters = 0.0
    selected_count = 0
    selected_km = 0.0
    selected_fuel_liters = 0.0

    with closing(iter_records(path)) as records:
        while batch := list(islice(records, batch_size)):
            for record in batch:
                total_records += 1
                vehicle = str(record["vehicle"])
                driver = str(record["driver"])
                km = float(record["kilometers"])
                fuel = float(record["fuel_liters"])

                drivers.add(driver)
                by_vehicle[vehicle] = by_vehicle.get(vehicle, 0.0) + km
                total_km += km
                total_fuel_liters += fuel

                if km > threshold:
                    selected_count += 1
                    selected_km += km
                    selected_fuel_liters += fuel

    sorted_drivers = sorted(drivers)
    return {
        "total_records": total_records,
        "unique_drivers_count": len(sorted_drivers),
        "unique_drivers": sorted_drivers,
        "total_distance": total_km,
        "total_fuel": total_fuel_liters,
        "distance_by_vehicle": {v: by_vehicle[v] for v in sorted(by_vehicle)},
        "threshold": threshold,
        "selected_count": selected_count,
        "selected_distance": selected_km,
        "selected_fuel": selected_fuel_liters,
    }
