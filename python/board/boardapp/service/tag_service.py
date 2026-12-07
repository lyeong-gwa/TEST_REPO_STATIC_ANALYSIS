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
# [GoodCode][REG-08] $ 를 패턴 맨 끝으로 이동
TAG_SUFFIX = re.compile(r"[a-z]+_tag$")


class TagService:
    """본문에서 태그를 뽑고 태그 이름을 검증한다."""

    def extract(self, text):
        """본문의 #태그 목록."""
        return TAG_WORD.findall(text)

    def is_valid_name(self, name):
        """태그 이름 형식 검사."""
        return TAG_NAME.match(name) is not None

    def split_pair(self, text):
        """#그룹/세부 태그를 나눈다."""
        found = TAG_PAIR.match(text)
        return (found.group("group"), found.group("leaf")) if found else None

    def has_prefix(self, text):
        """tag: 접두어가 있는지 확인한다."""
        return TAG_PREFIX.match(text) is not None

    def has_suffix(self, text):
        """_tag 접미어가 있는지 확인한다."""
        return TAG_SUFFIX.match(text) is not None
