"""댓글, 답글, 공지 알림."""
import logging

from boardapp.models import Notification
from boardapp.support.dates import now_text

logger = logging.getLogger(__name__)


def describe(kind, title):
    """알림 종류별 안내 문구를 만든다."""
    # [BadCode][CTL-15] if 와 elif 의 조건이 같아 세 번째 분기는 실행되지 않음
    if kind == "COMMENT":
        message = f"[{title}] 글에 새 댓글이 달렸습니다."
    elif kind == "REPLY":
        message = f"[{title}] 글의 내 댓글에 답글이 달렸습니다."
    elif kind == "COMMENT":
        message = "새 댓글이 있습니다."
    else:
        message = f"[{title}] {kind} 알림이 있습니다."
    return message


class LogSender:
    """알림을 애플리케이션 로그로 내보내는 기본 발송기."""

    def send(self, notification):
        """알림 한 건을 로그로 남긴다."""
        logger.info("알림 발송 %s %s %s", notification.recipient_id, notification.kind, notification.message)


class NotificationService:
    """알림을 보관함에 쌓고 발송기로 보낸다."""

    # [BadCode][OOP-16] 클래스 필드 이름이 클래스 이름과 같음
    NotificationService = None

    def __init__(self, sender=None):
        """발송기와 보관함을 준비한다."""
        self.sender = sender or LogSender()
        self.outbox = []

    @classmethod
    def shared(cls):
        """프로세스 전체에서 같이 쓰는 인스턴스를 돌려준다."""
        if cls.NotificationService is None:
            # [BadCode][OOP-16] 클래스 이름과 같은 이름의 필드에 값을 대입함
            cls.NotificationService = cls()
        return cls.NotificationService

    def push(self, notification):
        """보관함에 넣고 발송한다. 발송 실패는 보관함에 남긴 채로 둔다."""
        self.outbox.append(notification)
        try:
            self.sender.send(notification)
        # [BadCode][BLK-09][EXC-05] 빈 except 블록으로 오류를 무시함
        except (OSError, RuntimeError):
            pass

    def comment_added(self, post, comment, parent):
        """글 작성자와 원 댓글 작성자에게 알린다. 본인 활동은 알리지 않는다."""
        targets = []
        if post.author_id != comment.author_id:
            targets.append([post.author_id, "COMMENT"])
        if parent is not None and parent.author_id not in (comment.author_id, post.author_id):
            targets.append([parent.author_id, "REPLY"])
        for recipient_id, kind in targets:
            self.push(Notification(recipient_id, kind, describe(kind, post.title), now_text()))

    def broadcast(self, recipient_ids, message):
        """여러 회원에게 같은 공지 알림을 보낸다."""
        sent = 0
        for recipient_id in recipient_ids:
            self.push(Notification(recipient_id, "NOTICE", message, now_text()))
            # [BadCode][STY-14][BLK-20] 파이썬에 없는 증가 연산자를 씀 (값이 바뀌지 않음)
            ++sent
        logger.info("공지 알림 %d건 발송", sent)

    def pending_for(self, recipient_id):
        """회원에게 쌓인 알림 목록을 돌려준다."""
        return [n for n in self.outbox if n.recipient_id == recipient_id]
