"""날짜, 파일 이름, IP 허용 목록, 비밀번호 해시 테스트."""
from datetime import datetime

from boardapp.support import dates, file_names
from boardapp.support.ip_matcher import IpAllowList
from boardapp.support.passwords import PasswordHasher

NOW = datetime(2026, 12, 5, 12, 0, 0)


def test_relative_label():
    """작성 시각의 상대 표기."""
    assert dates.relative_label("2026-12-05 11:59:30", NOW) == "방금 전"
    assert dates.relative_label("2026-12-05 11:30:00", NOW) == "30분 전"
    assert dates.relative_label("2026-12-05 09:00:00", NOW) == "3시간 전"
    assert dates.relative_label("2026-11-30 09:00:00", NOW) == "2026-11-30"


def test_recent_days_and_between():
    """최근 일자 목록과 일수 계산."""
    assert dates.recent_days(NOW, 3) == ["2026-12-03", "2026-12-04", "2026-12-05"]
    assert dates.days_between("2026-12-01 23:00:00", "2026-12-05 01:00:00") == 4


def test_file_names():
    """표시용 이름 정리와 Content-Type 추정."""
    assert file_names.sanitize("../../etc/passwd") == "passwd"
    assert file_names.sanitize("C:\\temp\\보고서?.pdf") == "보고서_.pdf"
    assert file_names.guess_content_type("photo.JPG") == "image/jpeg"
    assert file_names.guess_content_type("archive.tar") == "application/octet-stream"
    assert file_names.is_allowed("notes.txt")
    assert not file_names.is_allowed("run.exe")
    assert file_names.stored_name("a.png").endswith(".png")


def test_ip_allow_list():
    """허용 대역 검사. 형식이 잘못된 주소는 거부한다."""
    allow = IpAllowList(["127.0.0.0/8", "10.0.0.0/8"])
    assert allow.allows("127.0.0.1")
    assert allow.allows("10.20.30.40")
    assert not allow.allows("203.0.113.9")
    assert not allow.allows("not-an-ip")
    assert allow.describe() == ["127.0.0.0/8", "10.0.0.0/8"]


def test_password_hash_roundtrip():
    """해시한 비밀번호는 검증되고 다른 비밀번호는 거부된다."""
    hasher = PasswordHasher.instance()
    stored = hasher.hash("secret-pass")
    assert hasher.verify("secret-pass", stored)
    assert not hasher.verify("wrong-pass", stored)
    assert not hasher.verify("secret-pass", "plain-text")
    assert PasswordHasher.instance() is hasher
