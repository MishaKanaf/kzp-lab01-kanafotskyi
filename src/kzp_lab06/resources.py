"""Custom context manager for safe UTF-8 CSV stream handling."""

from __future__ import annotations

from pathlib import Path
from types import TracebackType
from typing import TextIO

from kzp_lab06.errors import DataError


class CsvSource:
    """Context manager opening a UTF-8 CSV file with newline=''."""

    def __init__(self, path: Path | str) -> None:
        self._path = Path(path)
        self._stream: TextIO | None = None

    @property
    def path(self) -> Path:
        return self._path

    @property
    def closed(self) -> bool:
        return self._stream is None or self._stream.closed

    def __enter__(self) -> TextIO:
        if self._stream is not None and not self._stream.closed:
            raise RuntimeError("CsvSource context manager is already active")
        try:
            self._stream = self._path.open("r", encoding="utf-8", newline="")
        except OSError as error:
            raise DataError(f"Cannot open CSV file: {self._path}") from error
        return self._stream

    def __exit__(
        self,
        exc_type: type[BaseException] | None,
        exc_val: BaseException | None,
        exc_tb: TracebackType | None,
    ) -> bool:
        if self._stream is not None:
            try:
                self._stream.close()
            finally:
                self._stream = None
        return False
