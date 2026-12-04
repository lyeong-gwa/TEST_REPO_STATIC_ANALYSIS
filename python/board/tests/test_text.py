"""support.text 테스트."""
from boardapp.support import text


def test_blank_and_spaces():
    """공백 판정과 공백 정리."""
    assert text.is_blank(None)
    assert text.is_blank("  \t ")
    assert not text.is_blank(" a ")
    assert text.normalize_spaces("  게시판   이용\t안내 ") == "게시판 이용 안내"


def test_truncate():
    """길이를 넘으면 말줄임표를 붙인다."""
    assert text.truncate("abcdef", 10) == "abcdef"
    assert text.truncate("abcdef", 4) == "abc…"


def test_mask_email():
    """이메일 앞 두 글자만 남긴다."""
    assert text.mask_email("chulsoo@example.com") == "ch*****@example.com"
    assert text.mask_email("a@example.com") == "a@example.com"


def test_validation_patterns():
    """이메일과 로그인 아이디 형식."""
    assert text.is_valid_email("user.name+tag@example.co.kr")
    assert not text.is_valid_email("user@@example.com")
    assert not text.is_valid_email(None)
    assert text.is_valid_login_id("user_01")
    assert not text.is_valid_login_id("1user")


def test_like_pattern_escapes_wildcards():
    """LIKE 와일드카드와 백슬래시를 escape 한다."""
    assert text.to_like_pattern("50%_off") == "%50\\%\\_off%"
    assert text.to_like_pattern("a\\b") == "%a\\\\b%"


def test_strip_control_and_keywords():
    """제어 문자 제거와 검색어 분리."""
    assert text.strip_control_chars("가\x07나\n다") == "가나\n다"
    assert text.split_keywords(" flask  sqlite flask ") == ["flask", "sqlite"]
