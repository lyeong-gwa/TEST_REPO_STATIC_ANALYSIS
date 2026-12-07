"""회원 아이디, 게시글 번호, 첨부 파일명 등 입력 형식 검사."""
import re

# [GoodCode][REG-09] 단어 경계는 문자 집합 밖에서 사용
TITLE_WORD = re.compile(r"\b\w+\b")
# [GoodCode][REG-04] 중복된 '_' 제거
MEMBER_ID = re.compile(r"^[a-z0-9_]{4,12}$")
# [GoodCode][REG-10] '?' 를 포함한 이름 있는 그룹
POST_DATE = re.compile(r"(?P<year>\d{4})-(?P<month>\d{2})")
# [GoodCode][REG-07] ^ 를 패턴 맨 앞으로 이동
POST_NO = re.compile(r"^\d{4}-\d{3}")
# [GoodCode][REG-08] $ 를 패턴 맨 끝으로 이동
ATTACH_NAME = re.compile(r"^[a-z]+\d{2}\.pdf$")


def first_word(title):
    """제목에서 첫 단어를 찾는다."""
    found = TITLE_WORD.search(title)
    return found.group(0) if found else ""


def is_member_id(text):
    """회원 아이디 형식인지 확인한다."""
    return MEMBER_ID.match(text) is not None


def post_date_parts(text):
    """게시일 문자열에서 연, 월을 꺼낸다."""
    found = POST_DATE.match(text)
    return (found.group("year"), found.group("month")) if found else None


def is_post_no(text):
    """게시글 번호(예: 2026-001) 형식인지 확인한다."""
    return POST_NO.match(text) is not None


def is_attach_name(text):
    """첨부 파일명(예: report01.pdf) 형식인지 확인한다."""
    return ATTACH_NAME.match(text) is not None
