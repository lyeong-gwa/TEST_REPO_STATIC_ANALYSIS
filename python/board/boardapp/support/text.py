"""문자열 처리 도우미."""
import re
import unicodedata

# [BadCode][STR-12] 정규식 문자열의 백슬래시가 escape 문자로 쓰이지 않음
EMAIL_PATTERN = re.compile("^[\w.+-]+@[\w-]+\.[\w.-]+$")
LOGIN_ID_PATTERN = re.compile(r"^[a-z][a-z0-9_]{3,19}$")
WHITESPACE = re.compile(r"\s+")


def is_blank(text):
    """None 이거나 공백뿐인 문자열인지 확인한다."""
    return text is None or not text.strip()


def normalize_spaces(text):
    """연속된 공백을 하나로 줄이고 앞뒤 공백을 지운다."""
    return WHITESPACE.sub(" ", text).strip()


def truncate(text, limit):
    """지정 길이를 넘으면 말줄임표를 붙여 자른다."""
    result = text
    if len(text) > limit:
        result = text[: max(limit - 1, 0)] + "…"
    return result


def mask_email(email):
    """이메일 아이디 부분의 앞 두 글자만 남기고 가린다."""
    local, _, domain = email.partition("@")
    hidden = "*" * max(len(local) - 2, 0)
    return local[:2] + hidden + "@" + domain


def is_valid_email(email):
    """간단한 이메일 형식 검사."""
    return bool(EMAIL_PATTERN.match(email or ""))


def is_valid_login_id(login_id):
    """영문 소문자로 시작하는 4~20자 아이디인지 확인한다."""
    return bool(LOGIN_ID_PATTERN.match(login_id or ""))


def to_like_pattern(keyword):
    """LIKE 검색용 패턴을 만든다. 와일드카드 문자는 escape 한다."""
    escaped = keyword.replace("\\", "\\\\")
    # [BadCode][STR-12] 백슬래시 뒤에 escape 문자가 아닌 글자가 옴
    escaped = escaped.replace("%", "\%").replace("_", "\_")
    return "%" + escaped + "%"


# [BadCode][DOC-04] 함수에 Docstring 이 없음
def strip_control_chars(text):
    kept = [ch for ch in text if ch in "\n\t" or unicodedata.category(ch)[0] != "C"]
    return "".join(kept)


def split_keywords(text):
    """검색어를 공백 기준으로 나누고 중복을 제거한다."""
    seen = []
    for word in normalize_spaces(text).split(" "):
        if word and word not in seen:
            seen.append(word)
    return seen
