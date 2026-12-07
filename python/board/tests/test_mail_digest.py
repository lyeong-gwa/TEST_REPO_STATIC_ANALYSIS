"""요약 처리 모듈 테스트."""
from boardapp.service import mail_digest


def test_mail_digest_overview():
    """요약 클래스들의 기본 동작."""
    result = mail_digest.mail_digest_overview()
    assert result["mail"] == "요약 메일: kim"
    assert len(result["mailers"]) == 2
    assert result["rows"] == ["mail_digest 고정"]
    assert result["read"] == ["a", "b"]
    assert result["same"]
    assert result["name"] == "kim"
    assert result["entry"] == "작성자"
    assert result["accounts"] == 0
    assert result["sessions"] == 1
    assert len(result["cleaners"]) == 2


def test_mail_digest_unsafe_classes_are_declared():
    """생성하면 오류가 나는 클래스는 선언만 해 둔다."""
    assert len(mail_digest.UNSAFE) == 2
    assert mail_digest.mail_digest_pages(25) == 3
