"""고정글 처리: 발송기 계층, 보드, 순회, 소멸 처리."""
# [GoodCode][MOD-05] 필요한 이름만 명시적으로 import 함
from boardapp.support.paging import page_count

CLOSED = []


def pinned_post_pages(total):
    """고정글 전체 건수로 목록 페이지 수를 계산한다."""
    return page_count(total, 10)


class PinnedMailer:
    """고정글 메일 발송기."""

    def send(self, to):
        """수신자에게 보낼 본문을 만든다."""
        return "고정글 메일: " + to


class PinnedBulkMailer(PinnedMailer):
    """묶음 고정글 메일 발송기."""

    def send(self, to, cc="", bcc=""):
        """수신자, 참조, 숨은 참조를 붙여 본문을 만든다."""
        return "묶음 고정글 메일: " + to + cc + bcc


class PinnedBoard:
    """고정글 보드의 행 목록."""

    def __init__(self, name):
        """보드 이름을 정하고 행 목록을 준비한다."""
        self.name = name