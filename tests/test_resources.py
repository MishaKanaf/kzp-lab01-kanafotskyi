"""Tests for custom CsvSource context manager."""

from pathlib import Path

import pytest

from kzp_lab06.errors import DataError
from kzp_lab06.resources import CsvSource


def test_csv_source_closes_on_normal_exit_and_exception(tmp_path: Path) -> None:
    sample = tmp_path / "sample.csv"
    sample.write_text("vehicle,driver,date,kilometers,fuel_liters\n", encoding="utf-8")

    source = CsvSource(sample)
    assert source.closed is True

    with source as stream:
        assert source.closed is False
        assert "vehicle" in stream.readline()
    assert source.closed is True

    with pytest.raises(RuntimeError), source as stream:
        assert not stream.closed
        raise RuntimeError("Read failure")
    assert source.closed is True


def test_csv_source_reentry_and_missing_file(tmp_path: Path) -> None:
    sample = tmp_path / "sample.csv"
    sample.write_text("vehicle,driver,date,kilometers,fuel_liters\n", encoding="utf-8")

    source = CsvSource(sample)
    with source, pytest.raises(RuntimeError), source:
        pass
    assert source.closed is True

    with pytest.raises(DataError) as exc_info, CsvSource(tmp_path / "missing.csv"):
        pass
    assert isinstance(exc_info.value.__cause__, OSError)
