"""Предметний аналіз записів поїздок автопарку (Варіант №7)."""

from __future__ import annotations

from collections.abc import Iterable, Sequence
from .models import DetailedTripProtocol, FleetSummary, TripProtocol

DEFAULT_THRESHOLD = 100.0


def filter_above_threshold(
    records: Iterable[dict[str, object]],
    threshold: float = DEFAULT_THRESHOLD,
) -> list[dict[str, object]]:
    """Відбирає поїздки зі строгим перевищенням дистанції (kilometers > threshold)."""
    return [record for record in records if float(record["kilometers"]) > threshold]


def distance_by_vehicle(records: Iterable[dict[str, object]]) -> dict[str, float]:
    """Обчислює сумарний пробіг за кожним транспортним засобом у стабільному порядку."""
    totals: dict[str, float] = {}
    for record in records:
        vehicle = str(record["vehicle"])
        totals[vehicle] = totals.get(vehicle, 0.0) + float(record["kilometers"])
    return {vehicle: totals[vehicle] for vehicle in sorted(totals)}


def unique_drivers(records: Iterable[dict[str, object]]) -> set[str]:
    """Повертає множину унікальних водіїв автопарку."""
    return {str(record["driver"]) for record in records}


def total_distance(records: Iterable[dict[str, object]]) -> float:
    """Обчислює загальну дистанцію поїздок у кілометрах."""
    return sum(float(record["kilometers"]) for record in records)


def total_fuel(records: Iterable[dict[str, object]]) -> float:
    """Обчислює загальну витрату пального у літрах."""
    return sum(float(record["fuel_liters"]) for record in records)


def summarize(
    records: list[dict[str, object]],
    *metrics: str,
    threshold: float = DEFAULT_THRESHOLD,
    **labels: str,
) -> dict[str, object]:
    """Обчислює довільні вибрані метрики для записів понад поріг дистанції."""
    selected = filter_above_threshold(records, threshold=threshold)
    allowed_metrics = {"kilometers", "fuel_liters"}
    unknown = [metric for metric in metrics if metric not in allowed_metrics]
    if unknown:
        raise ValueError(f"Невідома метрика: {unknown[0]}")

    unknown_labels = [key for key in labels if key not in metrics]
    if unknown_labels:
        raise ValueError(f"Невідомий підпис метрики: {unknown_labels[0]}")

    result: dict[str, object] = {"count": len(selected)}
    for metric in metrics:
        label = labels.get(metric, metric)
        if label in result:
            raise ValueError(f"Конфлікт назви метрики у підсумку: {label}")
        result[label] = sum(float(record[metric]) for record in selected)
    return result


def make_summary(
    records: list[dict[str, object]],
    threshold: float = DEFAULT_THRESHOLD,
) -> dict[str, object]:
    """Формує повний детермінований словник показників для текстового звіту."""
    selected = filter_above_threshold(records, threshold=threshold)
    drivers = sorted(unique_drivers(records))
    return {
        "total_records": len(records),
        "unique_drivers_count": len(drivers),
        "unique_drivers": drivers,
        "total_distance": total_distance(records),
        "total_fuel": total_fuel(records),
        "distance_by_vehicle": distance_by_vehicle(records),
        "threshold": threshold,
        "selected_count": len(selected),
        "selected_distance": total_distance(selected),
        "selected_fuel": total_fuel(selected),
    }


def summarize_fuel_need(trips: Iterable[TripProtocol]) -> FleetSummary:
    """Polymorphically summarize fuel consumption across TripProtocol items."""
    count = 0
    total_fuel_val = 0.0
    fuel_by_vehicle: dict[str, float] = {}
    for trip in trips:
        needed = trip.fuel_need()
        count += 1
        total_fuel_val += needed
        fuel_by_vehicle[trip.vehicle] = fuel_by_vehicle.get(trip.vehicle, 0.0) + needed
    return FleetSummary(
        count=count,
        total_fuel=total_fuel_val,
        fuel_by_vehicle=tuple(sorted(fuel_by_vehicle.items())),
    )


def filter_trips_above_threshold(
    trips: Sequence[DetailedTripProtocol],
    threshold: float = DEFAULT_THRESHOLD,
) -> list[DetailedTripProtocol]:
    """Filter trip objects strictly exceeding threshold distance."""
    return [trip for trip in trips if trip.kilometers > threshold]


def distance_by_trip_vehicle(trips: Iterable[DetailedTripProtocol]) -> dict[str, float]:
    """Aggregate total distance per vehicle from trip objects."""
    totals: dict[str, float] = {}
    for trip in trips:
        totals[trip.vehicle] = totals.get(trip.vehicle, 0.0) + trip.kilometers
    return dict(sorted(totals.items()))


def unique_trip_drivers(trips: Iterable[DetailedTripProtocol]) -> set[str]:
    """Return unique drivers from trip objects."""
    return {trip.driver for trip in trips}


def total_trip_kilometers(trips: Iterable[DetailedTripProtocol]) -> float:
    """Sum total kilometers across trip objects."""
    return sum(trip.kilometers for trip in trips)


def total_trip_fuel_need(trips: Iterable[TripProtocol]) -> float:
    """Polymorphically sum fuel_need() across TripProtocol objects."""
    return sum(trip.fuel_need() for trip in trips)


def summarize_trip_metrics(
    trips: Sequence[DetailedTripProtocol],
    *metrics: str,
    threshold: float = DEFAULT_THRESHOLD,
    **labels: str,
) -> dict[str, int | float]:
    """Summarize selected polymorphic metrics for trip objects."""
    filtered = filter_trips_above_threshold(trips, threshold=threshold)
    available: dict[str, float] = {
        "kilometers": total_trip_kilometers(filtered),
        "fuel_liters": total_trip_fuel_need(filtered),
        "fuel_need": total_trip_fuel_need(filtered),
    }
    selected = metrics if metrics else ("kilometers", "fuel_need")
    result: dict[str, int | float] = {"count": len(filtered)}
    for metric in selected:
        if metric not in available:
            raise ValueError(f"Unknown metric: {metric!r}")
        label = labels.get(metric, metric)
        if label in result:
            raise ValueError(f"Duplicate metric label: {label!r}")
        result[label] = available[metric]
    return result
