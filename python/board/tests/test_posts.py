"""게시글 서비스와 내용 정책 테스트."""
import pytest

from boardapp.errors import ForbiddenError, InvalidInputError, NotFoundError
from boardapp.service.content_policy import ContentPolicy, normalize_tags
from boardapp.service.posts import PostService
from boardapp.support.paging import PageRequest
from tests.helpers import member_by_login

POLICY = ContentPolicy(["광고", "도박"])


def test_list_puts_notice_first(conn):
    """목록은 공지가 먼저 오고 카테고리로 거를 수 있다."""
    service = PostService(conn, POLICY)
    result = service.list_posts(None, PageRequest(1, 10))
    assert result.total == 4
    assert result.items[0].notice
    assert service.list_posts("FREE", PageRequest(1, 10)).total == 2
    with pytest.raises(NotFoundError):
        service.list_posts("NOPE", PageRequest(1, 10))


def test_create_and_view(conn):
    """등록한 글을 읽으면 조회수가 오른다."""
    service = PostService(conn, POLICY)
    author = member_by_login(conn, "user1")
    post = service.create(author, {"category": "QNA", "title": " 질문  있습니다 ", "content": "본문", "tags": "a, #b,a"})
    assert post.title == "질문 있습니다"
    assert post.tag_list() == ["a", "b"]
    assert service.view(post.id, None).view_count == 1


def test_policy_rejects_bad_content(conn):
    """금칙어, 빈 제목, 쓰기 금지 게시판, 일반 회원의 공지는 거부한다."""
    service = PostService(conn, POLICY)
    author = member_by_login(conn, "user1")
    with pytest.raises(InvalidInputError) as info:
        service.create(author, {"title": "도박 사이트", "content": "본문"})
    assert info.value.detail == "BLOCKED_WORD"
    with pytest.raises(InvalidInputError):
        service.create(author, {"title": " ", "content": "본문"})
    with pytest.raises(ForbiddenError):
        service.create(author, {"category": "ARCHIVE", "title": "제목", "content": "본문"})
    with pytest.raises(ForbiddenError):
        service.create(author, {"title": "제목", "content": "본문", "notice": True})


def test_update_rules(conn):
    """작성자만 수정할 수 있고 공지 설정은 관리자만 바꾼다."""
    service = PostService(conn, POLICY)
    owner = member_by_login(conn, "user1")
    other = member_by_login(conn, "user2")
    with pytest.raises(ForbiddenError):
        service.update(other, 2, {"title": "남의 글"})
    with pytest.raises(ForbiddenError):
        service.update(owner, 2, {"notice": True})
    updated = service.update(owner, 2, {"title": "수정한 제목", "tags": ["flask"]})
    assert updated.title == "수정한 제목"
    assert updated.tags == "flask"


def test_delete_and_hide(conn):
    """삭제한 글과 숨긴 글은 일반 회원에게 보이지 않는다."""
    service = PostService(conn, POLICY)
    owner = member_by_login(conn, "user2")
    admin = member_by_login(conn, "admin")
    service.delete(owner, 3)
    with pytest.raises(NotFoundError):
        service.get(3, owner)
    service.hide(4)
    with pytest.raises(NotFoundError):
        service.get(4, owner)
    assert service.get(4, admin).status == "H"


def test_like_once(conn):
    """좋아요는 한 번만 반영되고 자기 글에는 누를 수 없다."""
    service = PostService(conn, POLICY)
    user = member_by_login(conn, "user2")
    assert service.like(user, 1)
    assert not service.like(user, 1)
    assert service.get(1, user).like_count == 1
    with pytest.raises(InvalidInputError):
        service.like(member_by_login(conn, "user1"), 2)


def test_normalize_tags_limit():
    """태그는 10개까지만 허용한다."""
    assert normalize_tags(None) == ""
    with pytest.raises(InvalidInputError):
        normalize_tags([f"t{i}" for i in range(11)])
