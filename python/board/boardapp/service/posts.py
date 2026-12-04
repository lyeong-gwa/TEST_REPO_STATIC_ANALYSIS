"""게시글 등록, 조회, 수정, 삭제, 좋아요."""
from boardapp.errors import ForbiddenError, InvalidInputError, NotFoundError
from boardapp.models import PostDraft, PostStatus
from boardapp.repository.categories import CategoryRepository
from boardapp.repository.posts import PostRepository
from boardapp.service.content_policy import normalize_tags
from boardapp.support.dates import now_text
from boardapp.support.paging import PageResult
from boardapp.support.text import normalize_spaces, strip_control_chars

DEFAULT_CATEGORY = "FREE"


def is_admin(member):
    """회원이 있고 관리자인지 확인한다."""
    return member is not None and member.is_admin()


def check_owner(actor, post):
    """작성자 본인이나 관리자가 아니면 ForbiddenError 를 던진다."""
    # [BadCode][STY-10] or 양쪽에 같은 비교식을 씀
    allowed = actor.id == post.author_id or actor.id == post.author_id or actor.is_admin()
    if not allowed:
        raise ForbiddenError("작성자만 수정하거나 삭제할 수 있습니다")


class PostService:
    """게시글 업무 규칙."""

    def __init__(self, conn, policy):
        """저장소와 내용 정책을 준비한다."""
        self.posts = PostRepository(conn)
        self.categories = CategoryRepository(conn)
        self.policy = policy

    def category(self, code):
        """코드로 카테고리를 찾는다. 없으면 NotFoundError."""
        found = self.categories.find_by_code(code)
        if found is None:
            raise NotFoundError("카테고리를 찾을 수 없습니다", code)
        return found

    def list_posts(self, category_code, page):
        """공개 게시글 목록 한 페이지를 돌려준다."""
        category_id = self.category(category_code).id if category_code else None
        items = self.posts.find_page(category_id, page)
        return PageResult(items, self.posts.count_published(category_id), page)

    def get(self, post_id, viewer):
        """게시글을 찾는다. 숨김 글은 관리자에게만 보인다."""
        post = self.posts.find_by_id(post_id)
        hidden = post is not None and not post.is_visible() and not is_admin(viewer)
        if post is None or hidden or post.status == PostStatus.DELETED.value:
            raise NotFoundError("게시글을 찾을 수 없습니다", post_id)
        return post

    def view(self, post_id, viewer):
        """게시글을 읽고 조회수를 올린다."""
        post = self.get(post_id, viewer)
        self.posts.increment_views(post.id)
        post.view_count += 1
        return post

    def create(self, author, payload):
        """새 게시글을 등록한다."""
        category = self.category(str(payload.get("category", DEFAULT_CATEGORY)))
        if not category.writable:
            raise ForbiddenError("글을 쓸 수 없는 게시판입니다", category.code)
        title = normalize_spaces(str(payload.get("title", "")))
        content = strip_control_chars(str(payload.get("content", "")))
        self.policy.validate(title, content)
        notice = bool(payload.get("notice", False))
        if notice and not author.is_admin():
            raise ForbiddenError("공지는 관리자만 등록할 수 있습니다")
        tags = normalize_tags(payload.get("tags", []))
        post_id = self.posts.insert(category.id, author.id, title, content, notice, tags, now_text())
        return self.posts.find_by_id(post_id)

    def update(self, actor, post_id, payload):
        """제목, 내용, 태그, 공지 여부를 바꾼다."""
        post = self.get(post_id, actor)
        check_owner(actor, post)
        # [BadCode][CTL-06] 합칠 수 있는 if 문을 중첩함
        if "notice" in payload:
            if not actor.is_admin():
                raise ForbiddenError("공지 설정은 관리자만 바꿀 수 있습니다")
        post.title = normalize_spaces(str(payload.get("title", post.title)))
        post.content = strip_control_chars(str(payload.get("content", post.content)))
        self.policy.validate(post.title, post.content)
        post.notice = bool(payload.get("notice", post.notice))
        if "tags" in payload:
            post.tags = normalize_tags(payload["tags"])
        post.updated_at = now_text()
        self.posts.update(post)
        return post

    def delete(self, actor, post_id):
        """게시글을 삭제 상태로 바꾼다."""
        post = self.get(post_id, actor)
        check_owner(actor, post)
        self.posts.set_status(post.id, PostStatus.DELETED.value, now_text())

    def hide(self, post_id):
        """관리자가 게시글을 숨긴다."""
        post = self.posts.find_by_id(post_id)
        if post is None:
            raise NotFoundError("게시글을 찾을 수 없습니다", post_id)
        self.posts.set_status(post.id, PostStatus.HIDDEN.value, now_text())

    def like(self, member, post_id):
        """좋아요를 누른다. 처음 누른 경우에만 True."""
        post = self.get(post_id, member)
        if post.author_id == member.id:
            raise InvalidInputError("자신의 글에는 좋아요를 누를 수 없습니다")
        return self.posts.add_like(post.id, member.id)
