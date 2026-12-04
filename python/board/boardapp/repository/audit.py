"""감사 로그 테이블 접근."""
from boardapp.models import AuditEvent


class AuditRepository:
    """audit_events 테이블 기록과 조회."""

    def __init__(self, conn):
        """연결을 받아 둔다."""
        self.conn = conn

    def insert(self, event):
        """감사 로그 한 건을 저장한다."""
        cur = self.conn.execute(
            "INSERT INTO audit_events (actor_id, action, target, client_ip, occurred_at) VALUES (?, ?, ?, ?, ?)",
            (event.actor_id, event.action, event.target, event.client_ip, event.occurred_at),
        )
        self.conn.commit()
        return cur.lastrowid

    def recent(self, limit):
        """최근 감사 로그를 최신 순으로 돌려준다."""
        rows = self.conn.execute(
            "SELECT id, actor_id, action, target, client_ip, occurred_at FROM audit_events ORDER BY id DESC LIMIT ?",
            (limit,),
        ).fetchall()
        return [
            AuditEvent(r["actor_id"], r["action"], r["target"], r["client_ip"], r["occurred_at"], r["id"])
            for r in rows
        ]

    def count_by_action(self):
        """동작별 건수를 사전으로 돌려준다."""
        rows = self.conn.execute("SELECT action, COUNT(*) AS cnt FROM audit_events GROUP BY action").fetchall()
        return {r["action"]: r["cnt"] for r in rows}
