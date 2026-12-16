"""Object-oriented fleet trip model, protocols, and immutable summary."""

from __future__ import annotations

from dataclasses import dataclass
from datetime import date
import math
from typing import Protocol, runtime_checkable


class TripProtocol(Protocol):
    """Minimal structural contract for a fleet trip."""

    @property
    def vehicle(self) -> str:
        """Return vehicle name and registration plate."""

    def fuel_need(self) -> float:
        """Calculate expected fuel consumption in liters."""


@runtime_checkable
class DetailedTripProtocol(TripProtocol, Protocol):
    """Extended protocol exposing full trip attributes."""

    @property
    def driver(self) -> str:
        """Return driver name."""

    @property
    def date(self) -> date:
        """Return trip date."""

    @property
    def kilometers(self) -> float:
        """Return driven distance in km."""

    @property
    def fuel_liters(self) -> float:
        """Return base fuel consumption in liters."""


class Trip:
    """Base fleet trip entity with encapsulated state and validation."""

    def __init__(
        self,
        vehicle: str,
        driver: str,
        trip_date: date,
        kilometers: float,
        fuel_liters: float,
    ) -> None:
        self.vehicle = vehicle
        self.driver = driver
        self.date = trip_date
        self.kilometers = kilometers
        self.fuel_liters = fuel_liters

    @property
    def vehicle(self) -> str:
        return self._vehicle

    @vehicle.setter
    def vehicle(self, value: str) -> None:
        if not isinstance(value, str):
            raise ValueError("Vehicle must be a string")
        cleaned = value.replace("\r\n", "\n").replace("\r", "\n").strip()
        if not cleaned:
            raise ValueError("Vehicle cannot be empty")
        self._vehicle = cleaned

    @property
    def driver(self) -> str:
        return self._driver

    @driver.setter
    def driver(self, value: str) -> None:
        if not isinstance(value, str):
            raise ValueError("Driver must be a string")
        cleaned = value.replace("\r\n", "\n").replace("\r", "\n").strip()
        if not cleaned:
            raise ValueError("Driver cannot be empty")
        self._driver = cleaned

    @property
    def date(self) -> date:
        return self._date

    @date.setter
    def date(self, value: date) -> None:
        if not isinstance(value, date):
            raise ValueError("Date must be a datetime.date instance")
        self._date = value

    @property
    def kilometers(self) -> float:
        return self._kilometers

    @kilometers.setter
    def kilometers(self, value: float) -> None:
        if isinstance(value, bool) or not isinstance(value, int | float):
            raise ValueError("Kilometers must be numeric")
        numeric = float(value)
        if not math.isfinite(numeric) or numeric <= 0.0:
            raise ValueError("Kilometers must be a finite positive number")
        self._kilometers = numeric

    @property
    def fuel_liters(self) -> float:
        return self._fuel_liters

    @fuel_liters.setter
    def fuel_liters(self, value: float) -> None:
        if isinstance(value, bool) or not isinstance(value, int | float):
            raise ValueError("Fuel liters must be numeric")
        numeric = float(value)
        if not math.isfinite(numeric) or numeric < 0.0:
            raise ValueError("Fuel liters must be finite and non-negative")
        self._fuel_liters = numeric

    def fuel_need(self) -> float:
        return self.fuel_liters

    def sort_key(self) -> tuple[date, str, str, float]:
        return (self.date, self.vehicle, self.driver, self.kilometers)

    def __str__(self) -> str:
        display_vehicle = self.vehicle.replace("\n", "\\n")
        return (
            f"{display_vehicle} ({self.driver}, {self.date.isoformat()}): "
            f"{self.kilometers:.2f} km, {self.fuel_need():.2f} L"
        )

    def __repr__(self) -> str:
        return (
            f"{type(self).__name__}(vehicle={self.vehicle!r}, driver={self.driver!r}, "
            f"trip_date={self.date!r}, kilometers={self.kilometers!r}, "
            f"fuel_liters={self.fuel_liters!r})"
        )

    def __eq__(self, other: object) -> bool:
        if not isinstance(other, Trip):
            return NotImplemented
        return type(self) is type(other) and self._state_tuple() == other._state_tuple()

    def _state_tuple(self) -> tuple[object, ...]:
        return (self.vehicle, self.driver, self.date, self.kilometers, self.fuel_liters)


class PassengerTrip(Trip):
    """Passenger trip subtype with passenger load multiplier."""

    def __init__(
        self,
        vehicle: str,
        driver: str,
        trip_date: date,
        kilometers: float,
        fuel_liters: float,
        passenger_factor: float = 1.0,
    ) -> None:
        super().__init__(vehicle, driver, trip_date, kilometers, fuel_liters)
        self.passenger_factor = passenger_factor

    @property
    def passenger_factor(self) -> float:
        return self._passenger_factor

    @passenger_factor.setter
    def passenger_factor(self, value: float) -> None:
        if isinstance(value, bool) or not isinstance(value, int | float):
            raise ValueError("Passenger factor must be numeric")
        numeric = float(value)
        if not math.isfinite(numeric) or numeric <= 0.0:
            raise ValueError("Passenger factor must be positive")
        self._passenger_factor = numeric

    def fuel_need(self) -> float:
        return self.fuel_liters * self.passenger_factor

    def __repr__(self) -> str:
        return (
            f"PassengerTrip(vehicle={self.vehicle!r}, driver={self.driver!r}, "
            f"trip_date={self.date!r}, kilometers={self.kilometers!r}, "
            f"fuel_liters={self.fuel_liters!r}, passenger_factor={self.passenger_factor!r})"
        )

    def _state_tuple(self) -> tuple[object, ...]:
        return (*super()._state_tuple(), self.passenger_factor)


class CargoTrip(Trip):
    """Cargo trip subtype with cargo load multiplier and maneuvering surcharge."""

    def __init__(
        self,
        vehicle: str,
        driver: str,
        trip_date: date,
        kilometers: float,
        fuel_liters: float,
        cargo_factor: float = 1.0,
        load_surcharge: float = 0.0,
    ) -> None:
        super().__init__(vehicle, driver, trip_date, kilometers, fuel_liters)
        self.cargo_factor = cargo_factor
        self.load_surcharge = load_surcharge

    @property
    def cargo_factor(self) -> float:
        return self._cargo_factor

    @cargo_factor.setter
    def cargo_factor(self, value: float) -> None:
        if isinstance(value, bool) or not isinstance(value, int | float):
            raise ValueError("Cargo factor must be numeric")
        numeric = float(value)
        if not math.isfinite(numeric) or numeric <= 0.0:
            raise ValueError("Cargo factor must be positive")
        self._cargo_factor = numeric

    @property
    def load_surcharge(self) -> float:
        return self._load_surcharge

    @load_surcharge.setter
    def load_surcharge(self, value: float) -> None:
        if isinstance(value, bool) or not isinstance(value, int | float):
            raise ValueError("Load surcharge must be numeric")
        numeric = float(value)
        if not math.isfinite(numeric) or numeric < 0.0:
            raise ValueError("Load surcharge must be non-negative")
        self._load_surcharge = numeric

    def fuel_need(self) -> float:
        return self.fuel_liters * self.cargo_factor + self.load_surcharge

    def __repr__(self) -> str:
        return (
            f"CargoTrip(vehicle={self.vehicle!r}, driver={self.driver!r}, "
            f"trip_date={self.date!r}, kilometers={self.kilometers!r}, "
            f"fuel_liters={self.fuel_liters!r}, cargo_factor={self.cargo_factor!r}, "
            f"load_surcharge={self.load_surcharge!r})"
        )

    def _state_tuple(self) -> tuple[object, ...]:
        return (*super()._state_tuple(), self.cargo_factor, self.load_surcharge)


@dataclass(frozen=True)
class FleetSummary:
    """Immutable polymorphic fuel consumption summary."""

    count: int
    total_fuel: float
    fuel_by_vehicle: tuple[tuple[str, float], ...]
