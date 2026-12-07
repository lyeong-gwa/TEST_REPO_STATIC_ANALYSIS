"""고정글 처리 모듈 테스트."""
from boardapp.service import pinned_post


def test_pinned_post_overview():
    """고정글 클래스들의 기본 동작."""
    result = pinned_post.pinned_post_overview()
    assert result["mail"] == "고정글 메일: kim"
    assert len(result["mailers"]) == 2
    assert result["rows"] == ["pinned_post 고정"]
    assert result["read"] == ["a", "b"]
    assert result["same"]
    assert result["name"] == "kim"
    assert result["entry"] == "작성자"
    assert result["accounts"] == 0
    assert result["sessions"] == 1
    assert len(result["cleaners"]) == 2


def test_pinned_post_unsafe_classes_are_declared():
    """생성하면 오류가 나는 클래스는 선언만 해 둔다."""
    assert len(pinned_post.UNSAFE) == 2
    assert pinned_post.pinned_post_pages(25) == 3
