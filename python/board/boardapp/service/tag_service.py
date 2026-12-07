"""게시글 태그 추출과 태그 이름 검사."""
import re

# [GoodCode][REG-09] 단어 경계는 문자 집합 밖에서 사용
TAG_WORD = re.compile(r"#\w+\b")
# [GoodCode][REG-04] 중복된 '-' 제거
TAG_NAME = re.compile(r"^[-a-z0-9]{2,20}$")
# [GoodCode][REG-10] '?' 를 포함한 이름 있는 그룹
TAG_PAIR = re.compile(r"#(?P<group>[a-z]+)/(?P<leaf>[a-z]+)")
# [GoodCode][REG-07] ^ 를 패턴 맨 앞으로 이동
TAG_PREFIX = re.compile(r"^tag:[a-z]+")