"""회원 키, 점수, 참조 번호 같은 값 객체."""
import functools


@functools.lru_cache(maxsize=None)
def grade_rank(grade):
    """회원 등급 이름의 서열 번호를 돌려준다."""
    return ("BRONZE", "SILVER", "GOLD").index(grade)


# [GoodCode][OOP-03] __hash__ 와 함께 __eq__ 를 정의함
class MemberKey:
    """회원 번호로 식별하는 키."""

    def __init__(self, member_id):
        """회원 번호를 기억한다."""
        self.member_id = member_id

    def __eq__(self, other):
        """같은 회원 번호이면 같은 키로 본다."""
        return isinstance(other, MemberKey) and self.member_id == other.member_id

    def __hash__(self):
        """회원 번호로 해시 값을 만든다."""
        return hash(self.member_id)


# [GoodCode][OOP-03] __hash__ 와 함께 __eq__ 를 정의함
class TagName:
    """태그 이름으로 식별하는 값."""

    def __init__(self, name):
        """태그 이름을 기억한다."""
        self.name = name

    def __eq__(self, other):
        """같은 이름이면 같은 태그로 본다."""
        return isinstance(other, TagName) and self.name == other.name

    def __hash__(self):
        """태그 이름으로 해시 값을 만든다."""
        return hash(self.name)


# [GoodCode][OOP-03] __hash__ 와 함께 __eq__ 를 정의함
class PostRef:
    """게시글 번호로 식별하는 참조."""

    def __init__(self, post_id):
        """게시글 번호를 기억한다."""
        self.post_id = post_id

    def __eq__(self, other):
        """같은 게시글 번호이면 같은 참조로 본다."""
        return isinstance(other, PostRef) and self.post_id == other.post_id

    def __hash__(self):
        """게시글 번호로 해시 값을 만든다."""
        return hash(self.post_id)

