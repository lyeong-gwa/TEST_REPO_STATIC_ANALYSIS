"""회원 키, 점수, 참조 번호 같은 값 객체."""
import functools


@functools.lru_cache(maxsize=None)
def grade_rank(grade):
    """회원 등급 이름의 서열 번호를 돌려준다."""
    return ("BRONZE", "SILVER", "GOLD").index(grade)


# [BadCode][OOP-03] __hash__ 만 정의하고 __eq__ 를 정의하지 않음
class MemberKey:
    """회원 번호로 식별하는 키."""

    def __init__(self, member_id):
        """회원 번호를 기억한다."""
        self.member_id = member_id

    def __hash__(self):
        """회원 번호로 해시 값을 만든다."""
        return hash(self.member_id)


# [BadCode][OOP-03] __hash__ 만 정의하고 __eq__ 를 정의하지 않음
class TagName:
    """태그 이름으로 식별하는 값."""

    def __init__(self, name):
        """태그 이름을 기억한다."""
        self.name = name

    def __hash__(self):
        """태그 이름으로 해시 값을 만든다."""
        return hash(self.name)


# [BadCode][OOP-03] __hash__ 만 정의하고 __eq__ 를 정의하지 않음
class PostRef:
    """게시글 번호로 식별하는 참조."""

    def __init__(self, post_id):
        """게시글 번호를 기억한다."""
        self.post_id = post_id

    def __hash__(self):
        """게시글 번호로 해시 값을 만든다."""
        return hash(self.post_id)


# [BadCode][OOP-37] __lt__ 만 정의하고 나머지 순서 비교 메서드가 없음
class MemberScore:
    """회원 활동 점수."""

    def __init__(self, name, point):
        """이름과 점수를 기억한다."""
        self.name = name
        self.point = point

    def __lt__(self, other):
        """점수가 낮은 쪽이 앞선다."""
        return self.point < other.point


# [BadCode][OOP-37] __lt__ 만 정의하고 나머지 순서 비교 메서드가 없음
class PostRank:
    """게시글 인기 순위 값."""

    def __init__(self, post_id, score):
        """게시글 번호와 인기 점수를 기억한다."""
        self.post_id = post_id
        self.score = score

    def __lt__(self, other):
        """점수가 낮은 쪽이 앞선다."""
        return self.score < other.score


# [BadCode][OOP-37] __lt__ 만 정의하고 나머지 순서 비교 메서드가 없음
class FileSize:
    """첨부파일 크기."""

    def __init__(self, name, size):
        """파일 이름과 크기를 기억한다."""
        self.name = name
        self.size = size

    def __lt__(self, other):
        """크기가 작은 쪽이 앞선다."""
        return self.size < other.size


# [BadCode][OOP-38] __ne__ 만 정의하고 __eq__ 를 정의하지 않음
class AuthorRef:
    """작성자 회원 번호 참조."""

    def __init__(self, member_id):
        """회원 번호를 기억한다."""
        self.member_id = member_id

    def __ne__(self, other):
        """회원 번호가 다르면 다른 작성자로 본다."""
        return self.member_id != other.member_id


# [BadCode][OOP-38] __ne__ 만 정의하고 __eq__ 를 정의하지 않음
class CategoryRef:
    """카테고리 코드 참조."""

    def __init__(self, code):
        """카테고리 코드를 기억한다."""
        self.code = code

    def __ne__(self, other):
        """코드가 다르면 다른 카테고리로 본다."""
        return self.code != other.code


# [BadCode][OOP-38] __ne__ 만 정의하고 __eq__ 를 정의하지 않음
class AttachmentRef:
    """첨부파일 저장 이름 참조."""

    def __init__(self, stored_name):
        """저장 이름을 기억한다."""
        self.stored_name = stored_name

    def __ne__(self, other):
        """저장 이름이 다르면 다른 첨부파일로 본다."""
        return self.stored_name != other.stored_name


class DraftPost:
    """임시 저장 글. 제목이 있어야 유효하다."""

    def __init__(self, title, content):
        """제목과 내용을 기억한다."""
        self.title = title
        self.content = content
        # [BadCode][OOP-36] __init__ 에서 값을 반환함
        return len(self.title) > 0


class CommentDraft:
    """임시 저장 댓글. 내용이 있어야 유효하다."""

    def __init__(self, post_id, content):
        """글 번호와 내용을 기억한다."""
        self.post_id = post_id
        self.content = content
        # [BadCode][OOP-36] __init__ 에서 값을 반환함
        return len(self.content) > 0


class UploadDraft:
    """임시 저장 첨부파일. 크기가 0 보다 커야 유효하다."""

    def __init__(self, name, size):
        """파일 이름과 크기를 기억한다."""
        self.name = name
        self.size = size
        # [BadCode][OOP-36] __init__ 에서 값을 반환함
        return self.size > 0


class PostOwner:
    """게시글 작성자 확인용 객체."""

    def __init__(self, member_id):
        """작성자 회원 번호를 기억한다."""
        self.member_id = member_id

    def is_owner(self, member_id):
        """주어진 회원이 작성자인지 확인한다."""
        # [BadCode][STY-10][OOP-34] self 를 빠뜨려 매개변수끼리 비교함
        return member_id == member_id


class CommentOwner:
    """댓글 작성자 확인용 객체."""

    def __init__(self, author_id):
        """작성자 회원 번호를 기억한다."""
        self.author_id = author_id

    def can_delete(self, author_id, age_days, limit_days):
        """주어진 회원이 기한 안에 댓글을 지울 수 있는지 확인한다."""
        # [BadCode][STY-10][OOP-34] self 를 빠뜨려 매개변수끼리 비교하고 경과 일수를 자기 자신과 비교함
        return author_id == author_id and age_days <= age_days


class AttachmentOwner:
    """첨부파일 소유자 확인용 객체."""

    def __init__(self, owner_id):
        """소유자 회원 번호를 기억한다."""
        self.owner_id = owner_id

    def can_download(self, owner_id, size, limit):
        """주어진 회원이 크기 제한 안에서 내려받을 수 있는지 확인한다."""
        # [BadCode][STY-10][OOP-34] self 를 빠뜨려 매개변수끼리 비교하고 파일 크기를 자기 자신과 비교함
        return owner_id == owner_id and size < size
