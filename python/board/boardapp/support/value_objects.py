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


# [GoodCode][OOP-37] total_ordering 으로 나머지 순서 비교를 보완함
@functools.total_ordering
class MemberScore:
    """회원 활동 점수."""

    def __init__(self, name, point):
        """이름과 점수를 기억한다."""
        self.name = name
        self.point = point

    def __eq__(self, other):
        """점수가 같으면 같은 것으로 본다."""
        return self.point == other.point

    def __lt__(self, other):
        """점수가 낮은 쪽이 앞선다."""
        return self.point < other.point


# [GoodCode][OOP-37] total_ordering 으로 나머지 순서 비교를 보완함
@functools.total_ordering
class PostRank:
    """게시글 인기 순위 값."""

    def __init__(self, post_id, score):
        """게시글 번호와 인기 점수를 기억한다."""
        self.post_id = post_id
        self.score = score

    def __eq__(self, other):
        """점수가 같으면 같은 순위로 본다."""
        return self.score == other.score

    def __lt__(self, other):
        """점수가 낮은 쪽이 앞선다."""
        return self.score < other.score


# [GoodCode][OOP-37] total_ordering 으로 나머지 순서 비교를 보완함
@functools.total_ordering
class FileSize:
    """첨부파일 크기."""

    def __init__(self, name, size):
        """파일 이름과 크기를 기억한다."""
        self.name = name
        self.size = size

    def __eq__(self, other):
        """크기가 같으면 같은 것으로 본다."""
        return self.size == other.size

    def __lt__(self, other):
        """크기가 작은 쪽이 앞선다."""
        return self.size < other.size


# [GoodCode][OOP-38] __eq__ 와 __ne__ 를 함께 정의함
class AuthorRef:
    """작성자 회원 번호 참조."""

    def __init__(self, member_id):
        """회원 번호를 기억한다."""
        self.member_id = member_id

    def __eq__(self, other):
        """회원 번호가 같으면 같은 작성자로 본다."""
        return self.member_id == other.member_id

    def __ne__(self, other):
        """회원 번호가 다르면 다른 작성자로 본다."""
        return self.member_id != other.member_id


# [GoodCode][OOP-38] __eq__ 와 __ne__ 를 함께 정의함
class CategoryRef:
    """카테고리 코드 참조."""

    def __init__(self, code):
        """카테고리 코드를 기억한다."""
        self.code = code

    def __eq__(self, other):
        """코드가 같으면 같은 카테고리로 본다."""
        return self.code == other.code

    def __ne__(self, other):
        """코드가 다르면 다른 카테고리로 본다."""
        return self.code != other.code


# [GoodCode][OOP-38] __eq__ 와 __ne__ 를 함께 정의함
class AttachmentRef:
    """첨부파일 저장 이름 참조."""

    def __init__(self, stored_name):
        """저장 이름을 기억한다."""
        self.stored_name = stored_name

    def __eq__(self, other):
        """저장 이름이 같으면 같은 첨부파일로 본다."""
        return self.stored_name == other.stored_name

    def __ne__(self, other):
        """저장 이름이 다르면 다른 첨부파일로 본다."""
        return self.stored_name != other.stored_name


class DraftPost:
    """임시 저장 글. 제목이 있어야 유효하다."""

    def __init__(self, title, content):
        """제목과 내용을 기억한다."""
        self.title = title
        self.content = content
        # [GoodCode][OOP-36] 유효 여부를 속성에 저장함
        self.valid = len(self.title) > 0


class CommentDraft:
    """임시 저장 댓글. 내용이 있어야 유효하다."""

    def __init__(self, post_id, content):
        """글 번호와 내용을 기억한다."""
        self.post_id = post_id
        self.content = content
        # [GoodCode][OOP-36] 유효 여부를 속성에 저장함
        self.valid = len(self.content) > 0


class UploadDraft:
    """임시 저장 첨부파일. 크기가 0 보다 커야 유효하다."""

    def __init__(self, name, size):
        """파일 이름과 크기를 기억한다."""
        self.name = name
        self.size = size
        # [GoodCode][OOP-36] 유효 여부를 속성에 저장함
        self.valid = self.size > 0


class PostOwner:
    """게시글 작성자 확인용 객체."""

    def __init__(self, member_id):
        """작성자 회원 번호를 기억한다."""
        self.member_id = member_id

    def is_owner(self, member_id):
        """주어진 회원이 작성자인지 확인한다."""
        # [GoodCode][STY-10][OOP-34] 작성자 속성과 비교함
        return self.member_id == member_id


class CommentOwner:
    """댓글 작성자 확인용 객체."""

    def __init__(self, author_id):
        """작성자 회원 번호를 기억한다."""
        self.author_id = author_id

    def can_delete(self, author_id, age_days, limit_days):
        """주어진 회원이 기한 안에 댓글을 지울 수 있는지 확인한다."""
        # [GoodCode][STY-10][OOP-34] 작성자 속성과 비교하고 경과 일수를 기한과 비교함
        return self.author_id == author_id and age_days <= limit_days


class AttachmentOwner:
    """첨부파일 소유자 확인용 객체."""

    def __init__(self, owner_id):
        """소유자 회원 번호를 기억한다."""
        self.owner_id = owner_id

    def can_download(self, owner_id, size, limit):
        """주어진 회원이 크기 제한 안에서 내려받을 수 있는지 확인한다."""
        # [GoodCode][STY-10][OOP-34] 소유자 속성과 비교하고 파일 크기를 제한과 비교함
        return self.owner_id == owner_id and size < limit
