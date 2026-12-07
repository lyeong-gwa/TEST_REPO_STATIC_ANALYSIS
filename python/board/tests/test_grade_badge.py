"""배지 처리 모듈 테스트."""
from boardapp.service import grade_badge


def test_grade_badge_overview():
    """배지 클래스들의 기본 동작."""
    result = grade_badge.grade_badge_overview()
    assert result["mail"] == "배지 메일: kim"
    assert len(result["mailers"]) == 2
    assert result["rows"] == ["grade_badge 고정"]
    assert result["read"] == ["a", "b"]
    assert result["same"]
    assert result["name"] == "kim"
    assert result["entry"] == "작성자"
    assert result["accounts"] == 0
    assert result["sessions"] == 1
    assert len(result["cleaners"]) == 2


def test_grade_badge_unsafe_classes_are_declared():
    """생성하면 오류가 나는 클래스는 선언만 해 둔다."""
    assert len(grade_badge.UNSAFE) == 2
    assert grade_badge.grade_badge_pages(25) == 3
