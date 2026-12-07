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