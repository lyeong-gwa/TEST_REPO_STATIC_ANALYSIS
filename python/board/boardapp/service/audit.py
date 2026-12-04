"""감사 로그 기록과 조회."""
import logging

from boardapp.models import AuditEvent
from boardapp.repository.audit import AuditRepository
from boardapp.support.dates import now_text

logger = logging.getLogger(__name__)
RECENT_LIMIT = 50


class AuditService:
    """중요한 동작을 audit_events 테이블에 남긴다."""

    def __init__(self, conn):
        """저장소를 준비한다."""
        self.repo = AuditRepository(conn)

    def record(self, event):
        """감사 로그 한 건을 기록한다. 시각이 없으면 지금 시각을 쓴다."""
        if not event.occurred_at:
            event.occurred_at = now_text()
        event.id = self.repo.insert(event)
        logger.info("감사 로그 %s %s %s", event.actor_id, event.action, event.target)
        return event

    # [GoodCode][FUN-04] 이벤트 객체를 받아 파라미터를 줄임
    def record_note(self, event, note):
        """사유를 대상 문자열에 덧붙여 감사 로그를 기록한다."""
        if note:
            event.target = f"{event.target} 사유 {note}"
        return self.record(event)

    def recent(self, limit=RECENT_LIMIT):
        """최근 감사 로그를 돌려준다."""
        return self.repo.recent(limit)

    def summary(self):
        """동작별 건수를 돌려준다."""
        return self.repo.count_by_action()
