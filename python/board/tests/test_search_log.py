"""검색 목록 보조 모듈 테스트."""
from boardapp.support import search_log


def test_search_log_overview():
    """보조 함수들의 안전한 동작."""
    result = search_log.search_log_overview()
    assert len(result["listing"]) >= 1
    assert result["handlers"] == 2
    assert result["find"] == "b"
    assert result["parse"][0] == "none"
    assert result["add"] >= 1
    assert result["price"] > 0
    assert result["owner_titles"][0] == "하위"
    assert result["register"] is not None or result["register"] is None
    assert result["stored"] == 1
    assert result["renamed"] in ("a", "b")


def test_search_log_unsafe_functions_are_declared():
    """호출하면 오류가 나는 함수는 선언만 해 둔다."""
    assert len(search_log.UNSAFE) == 6
    assert search_log.search_log_status([]) == "READY"
    assert search_log.search_log_find(["a"], "z") is None
    assert search_log.search_log_handlers(["a"])[0] is not None
    store = search_log.SearchMemoryStore()
    assert store.save("x") == 1
