"""support.paging 테스트."""
from boardapp.support.paging import PageRequest, PageResult, page_count, page_window


def test_parse_uses_defaults_for_bad_values():
    """숫자가 아니거나 범위를 벗어난 값은 기본값으로 바꾼다."""
    page = PageRequest.parse("abc", "-5")
    assert page.page == 1
    assert page.size == 10
    assert PageRequest.parse("3", "500").size == 10


def test_offset():
    """OFFSET 계산."""
    assert PageRequest.parse("3", "20").offset == 40


# [GoodCode][DOC-04] 테스트 함수 Docstring 을 추가함
def test_page_count():
    """전체 페이지 수는 최소 1이다."""
    assert page_count(0, 10) == 1
    assert page_count(10, 10) == 1
    assert page_count(11, 10) == 2


def test_page_window():
    """현재 페이지를 가운데에 둔 번호 목록."""
    assert page_window(1, 3) == [1, 2, 3]
    assert page_window(5, 20) == [3, 4, 5, 6, 7]
    assert page_window(20, 20) == [16, 17, 18, 19, 20]


def test_page_result_dict():
    """응답 사전에 페이지 정보가 들어간다."""
    result = PageResult([], 25, PageRequest(2, 10))
    body = result.to_dict()
    assert body["pages"] == 3
    assert body["window"] == [1, 2, 3]
    assert body["items"] == []
