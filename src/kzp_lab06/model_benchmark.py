"""Compare memory and runtime of dictionary vs object models on 100,000 records."""

from __future__ import annotations

from collections.abc import Callable
import csv
import gc
from itertools import cycle, islice
import math
from pathlib import Path
from time import perf_counter
import tracemalloc

from kzp_lab06.analysis import DEFAULT_THRESHOLD
from kzp_lab06.loader import load_records, load_trips
from kzp_lab06.streaming import (
    analyze_in_memory,
    analyze_trips_in_memory,
    analyze_trips_streaming,
)

DEFAULT_SAMPLE_CSV = Path("data/input.csv")
DEFAULT_BENCHMARK_CSV = Path("reports/lab7-large-input.csv")
DEFAULT_RECORD_COUNT = 100_000


def generate_large_csv(
    sample_csv: Path,
    target_csv: Path,
    record_count: int = DEFAULT_RECORD_COUNT,
) -> Path:
    """Generate a large CSV dataset by repeating sample records."""
    with sample_csv.open("r", encoding="utf-8", newline="") as source:
        sample_rows = list(csv.DictReader(source))

    target_csv.parent.mkdir(parents=True, exist_ok=True)
    with target_csv.open("w", encoding="utf-8", newline="") as target:
        writer = csv.DictWriter(
            target, fieldnames=["vehicle", "driver", "date", "kilometers", "fuel_liters"]
        )
        writer.writeheader()
        for row in islice(cycle(sample_rows), record_count):
            writer.writerow(row)
    return target_csv


def _measure(func: Callable[[], object]) -> tuple[object, float, float]:
    """Measure peak memory in MiB (tracemalloc) and runtime in seconds."""
    gc.collect()
    tracemalloc.start()
    start = perf_counter()
    try:
        result = func()
        elapsed = perf_counter() - start
        _, peak_bytes = tracemalloc.get_traced_memory()
    finally:
        tracemalloc.stop()
    return result, peak_bytes / (1024 * 1024), elapsed


def _results_match(first: dict[str, object], second: dict[str, object]) -> bool:
    """Verify numerical and structural equivalence between analysis outputs."""
    if first["total_records"] != second["total_records"]:
        return False
    if first["unique_drivers"] != second["unique_drivers"]:
        return False
    for key in ("total_distance", "total_fuel"):
        if not math.isclose(float(first[key]), float(second[key]), rel_tol=1e-9, abs_tol=1e-6):  # type: ignore[arg-type]
            return False
    first_v = first["distance_by_vehicle"]
    second_v = second["distance_by_vehicle"]
    assert isinstance(first_v, dict) and isinstance(second_v, dict)
    if first_v.keys() != second_v.keys():
        return False
    return all(math.isclose(first_v[k], second_v[k], rel_tol=1e-9, abs_tol=1e-6) for k in first_v)


def compare_models(
    csv_path: Path,
    threshold: float = DEFAULT_THRESHOLD,
    batch_size: int = 1024,
) -> dict[str, object]:
    """Run two experiments comparing dictionary and object representations."""
    dict_records, dict_load_mem, dict_load_time = _measure(lambda: load_records(csv_path))
    assert isinstance(dict_records, list)
    del dict_records

    obj_trips, obj_load_mem, obj_load_time = _measure(lambda: load_trips(csv_path))
    assert isinstance(obj_trips, list)
    del obj_trips

    dict_res, dict_ana_mem, dict_ana_time = _measure(
        lambda: analyze_in_memory(csv_path, threshold=threshold)
    )
    obj_res, obj_ana_mem, obj_ana_time = _measure(
        lambda: analyze_trips_in_memory(csv_path, threshold=threshold)
    )
    stream_res, stream_ana_mem, stream_ana_time = _measure(
        lambda: analyze_trips_streaming(csv_path, threshold=threshold, batch_size=batch_size)
    )

    assert isinstance(dict_res, dict) and isinstance(obj_res, dict) and isinstance(stream_res, dict)
    matched = _results_match(dict_res, obj_res) and _results_match(obj_res, stream_res)

    load_change = ((obj_load_mem - dict_load_mem) / dict_load_mem) * 100.0
    ana_change = ((obj_ana_mem - dict_ana_mem) / dict_ana_mem) * 100.0
    stream_reduction = ((obj_ana_mem - stream_ana_mem) / obj_ana_mem) * 100.0

    return {
        "dict_load_mem_mib": dict_load_mem,
        "dict_load_time_s": dict_load_time,
        "obj_load_mem_mib": obj_load_mem,
        "obj_load_time_s": obj_load_time,
        "load_mem_change_pct": load_change,
        "dict_ana_mem_mib": dict_ana_mem,
        "dict_ana_time_s": dict_ana_time,
        "obj_ana_mem_mib": obj_ana_mem,
        "obj_ana_time_s": obj_ana_time,
        "ana_mem_change_pct": ana_change,
        "stream_ana_mem_mib": stream_ana_mem,
        "stream_ana_time_s": stream_ana_time,
        "stream_reduction_pct": stream_reduction,
        "results_match": matched,
        "summary": obj_res,
    }


def main() -> int:
    """Generate 100,000 records and print dictionary vs object benchmark."""
    csv_path = generate_large_csv(
        DEFAULT_SAMPLE_CSV,
        DEFAULT_BENCHMARK_CSV,
        record_count=DEFAULT_RECORD_COUNT,
    )
    csv_size_mib = csv_path.stat().st_size / (1024 * 1024)
    stats = compare_models(csv_path)
    summary = stats["summary"]
    assert isinstance(summary, dict)

    print("LAB 7 MODEL MEMORY BENCHMARK")
    print(f"Records: {DEFAULT_RECORD_COUNT}")
    print(f"Batch size: {1024}")
    print(f"CSV size: {csv_size_mib:.2f} MiB")
    print("EXPERIMENT 1: DATA LOADING")
    print("DICTIONARY LOADING")
    print(f"Peak memory: {stats['dict_load_mem_mib']:.3f} MiB")
    print(f"Execution time: {stats['dict_load_time_s']:.3f} s")
    print("OBJECT LOADING")
    print(f"Peak memory: {stats['obj_load_mem_mib']:.3f} MiB")
    print(f"Execution time: {stats['obj_load_time_s']:.3f} s")
    print(f"Object loading memory change: {stats['load_mem_change_pct']:.2f}%")
    print("EXPERIMENT 2: FULL ANALYSIS")
    print("DICTIONARY IN-MEMORY ANALYSIS")
    print(f"Peak memory: {stats['dict_ana_mem_mib']:.3f} MiB")
    print(f"Execution time: {stats['dict_ana_time_s']:.3f} s")
    print("OBJECT IN-MEMORY ANALYSIS")
    print(f"Peak memory: {stats['obj_ana_mem_mib']:.3f} MiB")
    print(f"Execution time: {stats['obj_ana_time_s']:.3f} s")
    print("OBJECT STREAMING ANALYSIS")
    print(f"Peak memory: {stats['stream_ana_mem_mib']:.3f} MiB")
    print(f"Execution time: {stats['stream_ana_time_s']:.3f} s")
    print("COMPARISON")
    print(f"Results match: {stats['results_match']}")
    print(f"Object analysis memory change: {stats['ana_mem_change_pct']:.2f}%")
    print(f"Streaming memory reduction: {stats['stream_reduction_pct']:.2f}%")
    print("CONTROL RESULTS")
    print(f"Total distance: {summary['total_distance']:.2f}")
    print(f"Total fuel: {summary['total_fuel']:.2f}")
    print(f"Unique drivers: {len(summary['unique_drivers'])}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
