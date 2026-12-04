"""댓글 등록, 조회, 삭제."""
from boardapp.errors import ForbiddenError, InvalidInputError, NotFoundError
from boardapp.models import Comment
from boardapp.repository.comments import CommentRepository
from boardapp.repository.posts import PostRepository
from boardapp.support.dates import now_text
from boardapp.support.text import is_blank, normalize_spaces

CONTENT_MAX = 1000


def build_tree(comments):
    """평평한 댓글 목록을 답글이 달린 트리로 만든다."""
    by_id = {c.id: c for c in comments}
    roots = []
    for comment in comments:
        parent = by_id.get(comment.parent_id)
        if parent is None:
            roots.append(comment)
        else:
            parent.replies.append(comment)
    return roots


class CommentService:
    """댓글 업무 규칙."""

    def __init__(self, conn, notifier=None):
        """저장소와 알림 서비스를 준비한다."""
        self.comments = CommentRepository(conn)
        self.posts = PostRepository(conn)
        self.notifier = notifier

    def visible_post(self, post_id):
        """댓글을 달 수 있는 공개 게시글을 찾는다."""
        post = self.posts.find_by_id(post_id)
        if post is None or not post.is_visible():
            raise NotFoundError("게시글을 찾을 수 없습니다", post_id)
        return post

    def list_for_post(self, post_id):
        """게시글의 댓글 트리를 돌려준다."""
        self.visible_post(post_id)
        return build_tree(self.comments.find_by_post(post_id))

    def add(self, author, post_id, payload):
        """댓글이나 답글을 등록하고 관련 회원에게 알린다."""
        post = self.visible_post(post_id)
        content = normalize_spaces(str(payload.get("content", "")))
        if is_blank(content) or len(content) > CONTENT_MAX:
            raise InvalidInputError("댓글은 1자 이상 1000자 이하로 입력해 주세요")
        parent_id = payload.get("parent_id")
        parent = self.comments.find_by_id(parent_id) if parent_id is not None else None
        if parent_id is not None and parent is None:
            raise NotFoundError("원 댓글을 찾을 수 없습니다", parent_id)
        # [BadCode][CTL-06] 합칠 수 있는 if 문을 중첩함
        if parent is not None:
            if parent.post_id != post_id:
                raise InvalidInputError("다른 게시글의 댓글에는 답글을 달 수 없습니다")
        comment = Comment(0, post_id, author.id, parent_id, content, False, now_text())
        comment.id = self.comments.insert(comment)
        if self.notifier is not None:
            self.notifier.comment_added(post, comment, parent)
        return comment

    def delete(self, actor, comment_id):
        """작성자나 관리자가 댓글을 삭제한다."""
        comment = self.comments.find_by_id(comment_id)
        if comment is None or comment.deleted:
            raise NotFoundError("댓글을 찾을 수 없습니다", comment_id)
        if comment.author_id != actor.id and not actor.is_admin():
            raise ForbiddenError("작성자만 댓글을 삭제할 수 있습니다")
        self.comments.mark_deleted(comment.id)

    def count(self, post_id):
        """게시글의 살아 있는 댓글 수를 돌려준다."""
        return self.comments.count_by_post(post_id)
