"""Tests for minimal and extended runtime_checkable protocols."""

from datetime import date
import math

from kzp_lab06.analysis import summarize_fuel_need, total_trip_fuel_need
from kzp_lab06.models import DetailedTripProtocol, PassengerTrip


class CustomElectricShuttle:
    """Independent class implementing DetailedTripProtocol without inheritance."""

    def __init__(self, vehicle: str, driver: str, trip_date: date, kilometers: float) -> None:
        self._vehicle = vehicle
        self._driver = driver
        self._date = trip_date
        self._kilometers = kilometers
        self._fuel_liters = 0.0

    @property
    def vehicle(self) -> str:
        return self._vehicle

    @property
    def driver(self) -> str:
        return self._driver

    @property
    def date(self) -> date:
        return self._date

    @property
    def kilometers(self) -> float:
        return self._kilometers

    @property
    def fuel_liters(self) -> float:
        return self._fuel_liters

    def fuel_need(self) -> float:
        return self._kilometers * 0.08


def test_runtime_checkable_detailed_protocol_and_duck_typing() -> None:
    shuttle = CustomElectricShuttle("ElectroBus-01", "Driver E", date(2026, 9, 7), 150.0)
    passenger = PassengerTrip("Renault Master", "Driver A", date(2026, 9, 1), 100.0, 10.0)

    assert isinstance(shuttle, DetailedTripProtocol)
    assert isinstance(passenger, DetailedTripProtocol)

    summary = summarize_fuel_need([shuttle, passenger])
    assert summary.count == 2
    assert math.isclose(summary.total_fuel, 22.0)
    assert math.isclose(total_trip_fuel_need([shuttle, passenger]), 22.0)
