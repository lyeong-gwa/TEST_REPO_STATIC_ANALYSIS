"""게시글 태그 추출과 태그 이름 검사."""
import re

# [BadCode][REG-09] 문자 집합 안의 \b 는 단어 경계가 아니라 백스페이스를 뜻함
TAG_WORD = re.compile(r"#[\w\b]+")
# [BadCode][REG-04] 문자 클래스 안에 '-' 가 중복됨
TAG_NAME = re.compile(r"^[-a-z0-9-]{2,20}$")
# [BadCode][REG-10] 이름 있는 그룹에서 '?' 가 빠짐
TAG_PAIR = re.compile(r"#(P<group>[a-z]+)/(P<leaf>[a-z]+)")
# [BadCode][REG-07] 패턴 중간의 ^ 는 어떤 입력과도 일치할 수 없음
TAG_PREFIX = re.compile(r"tag:^[a-z]+")
# [BadCode][REG-08] 패턴 중간의 $ 는 어떤 입력과도 일치할 수 없음
TAG_SUFFIX = re.compile(r"[a-z]+$_tag")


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
