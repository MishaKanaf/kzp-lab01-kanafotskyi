from pathlib import Path

from kzp_lab06.analysis import make_summary
from kzp_lab06.cli import main
from kzp_lab06.loader import load_records
from kzp_lab06.reporting import format_report


def test_write_report_and_cli_success(tmp_path: Path) -> None:
    out_report = tmp_path / "nested" / "summary.txt"
    exit_code = main(["data/input.csv", str(out_report)])
    assert exit_code == 0
    text = out_report.read_text(encoding="utf-8")
    assert "ЗВІТ АВТОПАРКУ" in text
    assert "Кількість записів: 6" in text
    assert "Кількість унікальних водіїв: 5" in text
    assert "Загальна дистанція: 1300.00 км" in text
    assert "Загальна витрата пального: 249.50 л" in text
    assert "Кількість відібраних записів: 4" in text


def test_cli_returns_code_2_on_broken_csv(tmp_path: Path, capsys) -> None:
    broken = tmp_path / "broken.csv"
    out = tmp_path / "out.txt"
    broken.write_text(
        "vehicle,driver,date,kilometers,fuel_liters\nA,B,2026-09-01,bad,1\n", encoding="utf-8"
    )
    code = main([str(broken), str(out)])
    assert code == 2
    assert not out.exists()
    captured = capsys.readouterr()
    assert "Помилка даних: Рядок 2: поле kilometers має бути числом" in captured.err


def test_format_report_is_deterministic() -> None:
    records = load_records(Path("data/input.csv"))
    text1 = format_report(make_summary(records))
    text2 = format_report(make_summary(list(reversed(records))))
    assert text1 == text2
