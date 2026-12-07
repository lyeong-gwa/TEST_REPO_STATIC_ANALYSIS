"""게시글 태그 추출과 태그 이름 검사."""
import re

# [GoodCode][REG-09] 단어 경계는 문자 집합 밖에서 사용
TAG_WORD = re.compile(r"#\w+\b")
# [GoodCode][REG-04] 중복된 '-' 제거
TAG_NAME = re.compile(r"^[-a-z0-9]{2,20}$")