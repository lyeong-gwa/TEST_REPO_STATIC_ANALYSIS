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