"""Генерація великого CSV та порівняння пам'яті й часу виконання."""

from __future__ import annotations

import csv
import gc
import math
import sys
import tracemalloc
from itertools import cycle, islice
from pathlib import Path
from time import perf_counter

from .analysis import DEFAULT_THRESHOLD
from .streaming import analyze_in_memory, analyze_streaming

SAMPLE_ROWS = [
    ("Renault Master (BC1234AA)", "Коваленко О. І.", "2026-09-01", "250.0", "22.5"),
    ("MAN TGX (BC5678KM)", "Бондаренко Т. В.", "2026-09-02", "600.0", "168.0"),
    ("Ford Transit (BC9012EH)", "Мельник С. П.", "2026-09-03", "150.0", "13.5"),
    ("Renault Master (BC1234AA)", "Коваленко О. І.", "2026-09-04", "100.0", "9.5"),
    ('Iveco Daily, "спецрейс"\nнічний', "Козак Р. О.", "2026-09-05", "120.0", "12.0"),
    ("MAN TGX (BC5678KM)", "Ткаченко В. М.", "2026-09-06", "80.0", "24.0"),
]


def generate_large_csv(path: Path, row_count: int = 100_000) -> Path:
    """Генерує великий CSV-файл із заданою кількістю записів поїздок."""
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open("w", encoding="utf-8", newline="") as target:
        writer = csv.writer(target)
        writer.writerow(["vehicle", "driver", "date", "kilometers", "fuel_liters"])
        for row in islice(cycle(SAMPLE_ROWS), row_count):
            writer.writerow(row)
    return path


def _measure(func, *args, **kwargs) -> tuple[dict[str, object], float, int]:
    """Вимірює час виконання та пікову виділену пам'ять Python."""
    gc.collect()
    tracemalloc.start()
    started = perf_counter()
    result = func(*args, **kwargs)
    elapsed = perf_counter() - started
    _, peak_bytes = tracemalloc.get_traced_memory()
    tracemalloc.stop()
    return result, elapsed, peak_bytes


def run_benchmark(
    csv_path: Path = Path("reports/large-input.csv"),
    row_count: int = 100_000,
    batch_size: int = 1024,
) -> dict[str, object]:
    """Виконує порівняльний експеримент in-memory та streaming підходів."""
    generate_large_csv(csv_path, row_count=row_count)
    csv_size_mib = csv_path.stat().st_size / (1024 * 1024)

    mem_res, mem_time, mem_peak = _measure(analyze_in_memory, csv_path, DEFAULT_THRESHOLD)
    str_res, str_time, str_peak = _measure(
        analyze_streaming, csv_path, DEFAULT_THRESHOLD, batch_size
    )

    matches = (
        mem_res["total_records"] == str_res["total_records"]
        and mem_res["unique_drivers"] == str_res["unique_drivers"]
        and math.isclose(float(mem_res["total_distance"]), float(str_res["total_distance"]))
        and math.isclose(float(mem_res["total_fuel"]), float(str_res["total_fuel"]))
        and math.isclose(float(mem_res["selected_distance"]), float(str_res["selected_distance"]))
    )

    mem_peak_mib = mem_peak / (1024 * 1024)
    str_peak_mib = str_peak / (1024 * 1024)
    reduction_pct = (1.0 - (str_peak / mem_peak)) * 100.0 if mem_peak > 0 else 0.0
    ratio = mem_peak / str_peak if str_peak > 0 else 0.0

    return {
        "row_count": row_count,
        "batch_size": batch_size,
        "csv_size_mib": csv_size_mib,
        "in_memory_peak_mib": mem_peak_mib,
        "in_memory_time_s": mem_time,
        "streaming_peak_mib": str_peak_mib,
        "streaming_time_s": str_time,
        "matches": matches,
        "reduction_pct": reduction_pct,
        "ratio": ratio,
        "total_distance": str_res["total_distance"],
        "total_fuel": str_res["total_fuel"],
        "unique_drivers_count": str_res["unique_drivers_count"],
    }


def main() -> int:
    """Точка входу benchmark-утиліти."""
    try:
        sys.stdout.reconfigure(encoding="utf-8")
    except (AttributeError, ValueError):
        pass
    stats = run_benchmark()
    print("CSV MEMORY BENCHMARK")
    print(f"Records: {stats['row_count']}")
    print(f"Batch size: {stats['batch_size']}")
    print(f"CSV size: {float(stats['csv_size_mib']):.2f} MiB")
    print("IN-MEMORY ANALYSIS")
    print(f"Peak memory: {float(stats['in_memory_peak_mib']):.3f} MiB")
    print(f"Execution time: {float(stats['in_memory_time_s']):.3f} s")
    print("STREAMING ANALYSIS")
    print(f"Peak memory: {float(stats['streaming_peak_mib']):.3f} MiB")
    print(f"Execution time: {float(stats['streaming_time_s']):.3f} s")
    print("COMPARISON")
    print(f"Results match: {stats['matches']}")
    print(f"Memory reduction: {float(stats['reduction_pct']):.2f}%")
    print(f"Memory ratio: {float(stats['ratio']):.2f}x")
    print("CONTROL RESULTS")
    print(f"Total distance: {float(stats['total_distance']):.2f}")
    print(f"Total fuel: {float(stats['total_fuel']):.2f}")
    print(f"Unique drivers: {stats['unique_drivers_count']}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
