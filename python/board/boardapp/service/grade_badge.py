"""배지 처리: 발송기 계층, 보드, 순회, 소멸 처리."""
# [GoodCode][MOD-05] 필요한 이름만 명시적으로 import 함
from boardapp.support.paging import page_count

CLOSED = []


def grade_badge_pages(total):
    """배지 전체 건수로 목록 페이지 수를 계산한다."""
    return page_count(total, 10)


class BadgeMailer:
    """배지 메일 발송기."""

    def send(self, to):
        """수신자에게 보낼 본문을 만든다."""
        return "배지 메일: " + to


class BadgeBulkMailer(BadgeMailer):
    """묶음 배지 메일 발송기."""
