"""Tests for dictionary vs object model memory benchmark."""

from pathlib import Path

from kzp_lab06.model_benchmark import compare_models, generate_large_csv


def test_compare_models_results_match_and_streaming_uses_less_memory(tmp_path: Path) -> None:
    large_csv = generate_large_csv(
        Path("data/input.csv"),
        tmp_path / "bench.csv",
        record_count=1200,
    )
    stats = compare_models(large_csv, batch_size=64)

    assert stats["results_match"] is True
    assert float(stats["stream_ana_mem_mib"]) < float(stats["obj_ana_mem_mib"])
