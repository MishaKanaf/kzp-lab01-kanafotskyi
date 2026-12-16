"""Behavioral tests for Trip, properties, subtypes, and FleetSummary."""

from dataclasses import FrozenInstanceError
from datetime import date
import math

import pytest

from kzp_lab06.models import CargoTrip, FleetSummary, PassengerTrip, Trip


def test_trip_properties_and_valid_updates() -> None:
    trip = Trip("Renault Master (BC1234AA)", "Driver A", date(2026, 9, 1), 250.0, 22.5)
    assert trip.vehicle == "Renault Master (BC1234AA)"
    assert trip.driver == "Driver A"
    assert trip.date == date(2026, 9, 1)
    assert trip.kilometers == 250.0
    assert trip.fuel_liters == 22.5

    trip.kilometers = 300.5
    trip.fuel_liters = 0.0
    assert trip.kilometers == 300.5
    assert trip.fuel_liters == 0.0


@pytest.mark.parametrize(
    ("attr", "bad_value"),
    [
        ("vehicle", ""),
        ("vehicle", "   \n  "),
        ("driver", ""),
        ("driver", "   "),
        ("date", "2026-09-01"),
        ("kilometers", 0.0),
        ("kilometers", -15.0),
        ("kilometers", math.nan),
        ("kilometers", math.inf),
        ("fuel_liters", -0.1),
        ("fuel_liters", math.nan),
    ],
)
def test_trip_setter_rejects_invalid_values_and_preserves_state(
    attr: str, bad_value: object
) -> None:
    trip = Trip("MAN TGX (BC5678KM)", "Driver B", date(2026, 9, 2), 600.0, 168.0)
    with pytest.raises(ValueError):
        setattr(trip, attr, bad_value)

    assert trip.vehicle == "MAN TGX (BC5678KM)"
    assert trip.driver == "Driver B"
    assert trip.date == date(2026, 9, 2)
    assert trip.kilometers == 600.0
    assert trip.fuel_liters == 168.0


def test_subtypes_polymorphic_fuel_need() -> None:
    passenger = PassengerTrip(
        "Renault Master (BC1234AA)",
        "Driver A",
        date(2026, 9, 1),
        200.0,
        20.0,
        passenger_factor=1.15,
    )
    cargo = CargoTrip(
        "MAN TGX (BC5678KM)",
        "Driver B",
        date(2026, 9, 2),
        200.0,
        20.0,
        cargo_factor=1.4,
        load_surcharge=5.0,
    )
    assert math.isclose(passenger.fuel_need(), 23.0)
    assert math.isclose(cargo.fuel_need(), 33.0)
    assert passenger.fuel_need() != cargo.fuel_need()


def test_special_methods_equality_and_sorting() -> None:
    t1 = PassengerTrip("Renault Master (BC1234AA)", "Driver A", date(2026, 9, 4), 100.0, 9.5)
    t2 = PassengerTrip("Renault Master (BC1234AA)", "Driver A", date(2026, 9, 4), 100.0, 9.5)
    t3 = CargoTrip("Renault Master (BC1234AA)", "Driver A", date(2026, 9, 4), 100.0, 9.5)

    assert t1 == t2
    assert t1 != t3
    assert t1.__eq__("other") is NotImplemented
    assert "Renault Master (BC1234AA)" in str(t1)
    assert "PassengerTrip(" in repr(t1)

    ordered = sorted(
        [t1, Trip("Ford", "Driver C", date(2026, 9, 1), 150.0, 13.5)], key=Trip.sort_key
    )
    assert ordered[0].date == date(2026, 9, 1)


def test_fleet_summary_dataclass_is_immutable() -> None:
    summary = FleetSummary(
        count=2,
        total_fuel=190.5,
        fuel_by_vehicle=(("MAN TGX (BC5678KM)", 168.0), ("Renault Master (BC1234AA)", 22.5)),
    )
    assert summary == FleetSummary(
        count=2,
        total_fuel=190.5,
        fuel_by_vehicle=(("MAN TGX (BC5678KM)", 168.0), ("Renault Master (BC1234AA)", 22.5)),
    )
    with pytest.raises(FrozenInstanceError):
        summary.count = 5  # type: ignore[misc]
