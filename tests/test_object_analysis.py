"""Tests for object analysis, CSV loader, and Lab 6 report compatibility."""

from datetime import date
import math
from pathlib import Path

import pytest

from kzp_lab06.analysis import (
    make_summary,
    distance_by_trip_vehicle,
    filter_trips_above_threshold,
    summarize_fuel_need,
    summarize_trip_metrics,
    unique_trip_drivers,
)
from kzp_lab06.errors import DataError
from kzp_lab06.loader import load_records, load_trips
from kzp_lab06.models import CargoTrip, PassengerTrip
from kzp_lab06.reporting import format_object_report, format_report


def test_load_trips_creates_subtypes_and_matches_lab6_report() -> None:
    csv_path = Path("data/input.csv")
    trips = load_trips(csv_path)
    records = load_records(csv_path)

    assert len(trips) == 6
    assert isinstance(trips[0], PassengerTrip)
    assert isinstance(trips[1], CargoTrip)
    assert format_object_report(trips) == format_report(make_summary(records))


def test_polymorphic_analysis_and_custom_metrics() -> None:
    trips = [
        PassengerTrip("Bus-1", "Driver A", date(2026, 9, 1), 150.0, 20.0, passenger_factor=1.2),
        CargoTrip(
            "Truck-1",
            "Driver B",
            date(2026, 9, 2),
            200.0,
            30.0,
            cargo_factor=1.5,
            load_surcharge=5.0,
        ),
        PassengerTrip("Bus-1", "Driver A", date(2026, 9, 3), 100.0, 10.0, passenger_factor=1.0),
    ]

    summary = summarize_fuel_need(trips)
    assert summary.count == 3
    assert math.isclose(summary.total_fuel, 24.0 + 50.0 + 10.0)
    assert summary.fuel_by_vehicle == (("Bus-1", 34.0), ("Truck-1", 50.0))

    filtered = filter_trips_above_threshold(trips, threshold=100.0)
    assert len(filtered) == 2
    assert distance_by_trip_vehicle(trips) == {"Bus-1": 250.0, "Truck-1": 200.0}
    assert unique_trip_drivers(trips) == {"Driver A", "Driver B"}

    custom = summarize_trip_metrics(
        trips,
        "kilometers",
        "fuel_need",
        threshold=100.0,
        kilometers="Distance",
        fuel_need="FuelNeed",
    )
    assert custom == {"count": 2, "Distance": 350.0, "FuelNeed": 74.0}


def test_empty_and_corrupted_csv_for_object_loader(tmp_path: Path) -> None:
    empty_csv = tmp_path / "empty.csv"
    empty_csv.write_text("vehicle,driver,date,kilometers,fuel_liters\n", encoding="utf-8")
    assert load_trips(empty_csv) == []

    bad_csv = tmp_path / "bad.csv"
    bad_csv.write_text(
        "vehicle,driver,date,kilometers,fuel_liters\nMAN TGX,Driver A,2026-09-01,-50,10\n",
        encoding="utf-8",
    )
    with pytest.raises(DataError):
        load_trips(bad_csv)
