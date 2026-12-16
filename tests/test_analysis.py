from datetime import date

import pytest

from kzp_lab06.analysis import (
    distance_by_vehicle,
    filter_above_threshold,
    make_summary,
    summarize,
    total_distance,
    total_fuel,
    unique_drivers,
)


def _sample_records() -> list[dict[str, object]]:
    return [
        {
            "vehicle": "MAN",
            "driver": "Бондаренко",
            "date": date(2026, 9, 2),
            "kilometers": 600.0,
            "fuel_liters": 168.0,
        },
        {
            "vehicle": "Renault",
            "driver": "Коваленко",
            "date": date(2026, 9, 1),
            "kilometers": 250.0,
            "fuel_liters": 22.5,
        },
        {
            "vehicle": "Renault",
            "driver": "Коваленко",
            "date": date(2026, 9, 4),
            "kilometers": 100.0,
            "fuel_liters": 9.5,
        },
    ]


def test_strict_threshold_and_collections() -> None:
    records = _sample_records()
    selected = filter_above_threshold(records, threshold=100.0)
    assert len(selected) == 2
    assert distance_by_vehicle(records) == {"MAN": 600.0, "Renault": 350.0}
    assert unique_drivers(records) == {"Бондаренко", "Коваленко"}
    assert total_distance(records) == 950.0
    assert total_fuel(records) == 200.0


def test_summarize_args_defaults_and_kwargs() -> None:
    records = _sample_records()
    res = summarize(
        records,
        "kilometers",
        "fuel_liters",
        threshold=100.0,
        kilometers="Дистанція",
        fuel_liters="Пальне",
    )
    assert res == {"count": 2, "Дистанція": 850.0, "Пальне": 190.5}


def test_summarize_rejects_unknown_metric_or_label() -> None:
    records = _sample_records()
    with pytest.raises(ValueError, match="Невідома метрика"):
        summarize(records, "unknown")
    with pytest.raises(ValueError, match="Невідомий підпис"):
        summarize(records, "kilometers", fuel_liters="Пальне")


def test_make_summary_empty_records() -> None:
    summary = make_summary([])
    assert summary["total_records"] == 0
    assert summary["unique_drivers_count"] == 0
    assert summary["total_distance"] == 0.0
