"""댓글 서비스와 알림 테스트."""
import pytest

from boardapp.errors import ForbiddenError, InvalidInputError, NotFoundError
from boardapp.service.comments import CommentService
from boardapp.service.notifications import NotificationService, describe
from tests.helpers import member_by_login


class BrokenSender:
    """항상 실패하는 발송기."""

    def send(self, notification):
        """발송 실패를 흉내 낸다."""
        raise OSError(notification.kind)


def test_tree_from_seed(conn):
    """시드 댓글은 답글이 원 댓글 아래에 달린 트리가 된다."""
    roots = CommentService(conn).list_for_post(2)
    assert len(roots) == 1
    assert roots[0].replies[0].content == "도움이 되었다니 다행입니다."


def test_add_reply_notifies(conn):
    """답글을 달면 글 작성자와 원 댓글 작성자가 알림을 받는다."""
    notifier = NotificationService()
    service = CommentService(conn, notifier)
    admin = member_by_login(conn, "admin")
    service.add(admin, 2, {"content": "관리자 답글", "parent_id": 1})
    assert [n.kind for n in notifier.pending_for(2)] == ["COMMENT"]
    assert [n.kind for n in notifier.pending_for(3)] == ["REPLY"]
    assert service.count(2) == 3


def test_add_rejects_invalid(conn):
    """빈 댓글, 없는 원 댓글, 다른 글의 원 댓글은 거부한다."""
    service = CommentService(conn)
    user = member_by_login(conn, "user1")
    with pytest.raises(InvalidInputError):
        service.add(user, 2, {"content": "   "})
    with pytest.raises(NotFoundError):
        service.add(user, 2, {"content": "답글", "parent_id": 999})
    with pytest.raises(InvalidInputError):
        service.add(user, 2, {"content": "답글", "parent_id": 3})


def test_delete_rules(conn):
    """다른 회원의 댓글은 지울 수 없고 지운 댓글은 내용이 가려진다."""
    service = CommentService(conn)
    with pytest.raises(ForbiddenError):
        service.delete(member_by_login(conn, "user1"), 1)
    service.delete(member_by_login(conn, "user2"), 1)
    roots = service.list_for_post(2)
    assert roots[0].to_dict()["content"] == "삭제된 댓글입니다."
    with pytest.raises(NotFoundError):
        service.delete(member_by_login(conn, "admin"), 1)


def test_notification_failures_are_kept():
    """발송에 실패해도 보관함에는 남는다."""
    notifier = NotificationService(BrokenSender())
    notifier.broadcast([1, 2], "점검 안내")
    assert len(notifier.outbox) == 2
    assert describe("COMMENT", "제목").startswith("[제목]")
    assert describe("SYSTEM", "제목") == "[제목] SYSTEM 알림이 있습니다."
