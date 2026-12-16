from pathlib import Path

import pytest

from kzp_lab06.benchmark import run_benchmark
from kzp_lab06.streaming import analyze_in_memory, analyze_streaming


def test_streaming_matches_in_memory_for_various_batch_sizes() -> None:
    path = Path("data/input.csv")
    expected = analyze_in_memory(path)
    for batch_size in (1, 2, 5, 64):
        assert analyze_streaming(path, batch_size=batch_size) == expected


def test_streaming_rejects_non_positive_batch_size() -> None:
    with pytest.raises(ValueError, match="batch_size"):
        analyze_streaming(Path("data/input.csv"), batch_size=0)


def test_benchmark_reduces_peak_memory(tmp_path: Path) -> None:
    stats = run_benchmark(csv_path=tmp_path / "bench.csv", row_count=3000, batch_size=128)
    assert stats["matches"] is True
    assert float(stats["streaming_peak_mib"]) < float(stats["in_memory_peak_mib"])
