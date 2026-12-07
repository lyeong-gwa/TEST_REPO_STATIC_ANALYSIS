"""게시글 본문에서 해시태그, 말머리, 링크 같은 키워드를 걸러낸다."""
import re

# [GoodCode][REG-09] 단어 경계는 문자 집합 밖에서 사용
NUMBER_TOKEN = re.compile(r"\b\d+\b")
# [GoodCode][REG-04] 중복된 ',' 제거
DELIMITER = re.compile(r"[\s,.]+")
# [GoodCode][REG-10] '?' 를 포함한 이름 있는 그룹
LOCALE = re.compile(r"(?P<lang>[a-z]{2})-(?P<region>[A-Z]{2})")
# [GoodCode][REG-07] ^ 를 패턴 맨 앞으로 이동
HEAD_TAG = re.compile(r"^\[공지\]\s\S+")
# [GoodCode][REG-08] $ 를 패턴 맨 끝으로 이동
BOARD_LINK = re.compile(r"^https?://[\w.]+/board$")


def number_tokens(text):
    """본문에 들어 있는 숫자 토큰 목록."""
    return NUMBER_TOKEN.findall(text)


def split_words(text):
    """구분자로 나눈 단어 목록."""
    return [w for w in DELIMITER.split(text) if w]


def locale_of(text):
    """언어 코드와 지역 코드를 꺼낸다."""
    found = LOCALE.match(text)
    return (found.group("lang"), found.group("region")) if found else None


def has_notice_head(title):
    """제목이 [공지] 말머리로 시작하는지 확인한다."""
    return HEAD_TAG.match(title) is not None


def is_board_link(url):
    """게시판 링크인지 확인한다."""
    return BOARD_LINK.match(url) is not None
