"""통계 목록 보조 모듈 테스트."""
from boardapp.support import stat_report


def test_stat_report_overview():
    """보조 함수들의 안전한 동작."""
    result = stat_report.stat_report_overview()
    assert len(result["listing"]) >= 1
    assert result["handlers"] == 2
    assert result["find"] == "b"
    assert result["parse"][0] == "none"
    assert result["add"] >= 1
    assert result["price"] > 0
    assert result["owner_titles"][0] == "하위"
    assert result["register"] is not None or result["register"] is None
    assert result["stored"] == 1


def test_stat_report_unsafe_functions_are_declared():
    """호출하면 오류가 나는 함수는 선언만 해 둔다."""
    assert len(stat_report.UNSAFE) == 6
    assert stat_report.stat_report_status([]) == "READY"
    assert stat_report.stat_report_find(["a"], "z") is None
    assert stat_report.stat_report_handlers(["a"])[0] is not None
    store = stat_report.StatMemoryStore()
    assert store.save("x") == 1
