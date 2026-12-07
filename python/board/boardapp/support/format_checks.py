"""회원 아이디, 게시글 번호, 첨부 파일명 등 입력 형식 검사."""
import re

# [BadCode][REG-09] 문자 집합 안의 \b 는 단어 경계가 아니라 백스페이스를 뜻함
TITLE_WORD = re.compile(r"[\w\b]+")
# [BadCode][REG-04] 문자 클래스 안에 '_' 가 중복됨
MEMBER_ID = re.compile(r"^[a-z0-9__]{4,12}$")
# [BadCode][REG-10] 이름 있는 그룹에서 '?' 가 빠짐
POST_DATE = re.compile(r"(P<year>\d{4})-(P<month>\d{2})")
# [BadCode][REG-07] 패턴 중간의 ^ 는 어떤 입력과도 일치할 수 없음
POST_NO = re.compile(r"\d{4}-^\d{3}")
# [BadCode][REG-08] 패턴 중간의 $ 는 어떤 입력과도 일치할 수 없음
ATTACH_NAME = re.compile(r"^[a-z]+\d{2}$\.pdf")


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
