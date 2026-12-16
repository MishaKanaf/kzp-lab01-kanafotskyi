"""Пакет лабораторної роботи №6: обробка даних автопарку (Варіант №7)."""

from .analysis import (
    DEFAULT_THRESHOLD,
    distance_by_vehicle,
    filter_above_threshold,
    make_summary,
    summarize,
    total_distance,
    total_fuel,
    unique_drivers,
)
from .errors import DataError
from .loader import iter_records, load_records
from .reporting import format_report, write_report

__all__ = [
    "DEFAULT_THRESHOLD",
    "DataError",
    "distance_by_vehicle",
    "filter_above_threshold",
    "format_report",
    "iter_records",
    "load_records",
    "make_summary",
    "summarize",
    "total_distance",
    "total_fuel",
    "unique_drivers",
    "write_report",
]
