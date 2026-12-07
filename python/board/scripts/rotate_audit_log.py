"""감사 로그에서 동작별 건수를 요약해 보여 주는 운영 스크립트.

사용법은 python scripts/rotate_audit_log.py <sqlite 파일> 이다.
"""
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent))

from boardapp.db import connect
from boardapp.repository.audit import AuditRepository

USAGE = "usage: rotate_audit_log.py DATABASE"


def summarize(database):
    """동작별 감사 로그 건수를 한 줄씩 문자열로 만든다."""
    conn = connect(database)
    try:
        counts = AuditRepository(conn).count_by_action()
    finally:
        conn.close()
    return [f"{action}: {counts[action]}" for action in sorted(counts)]


if __name__ == "__main__":
    if len(sys.argv) < 2:
        print(USAGE)
        # [GoodCode][CTL-18] 스크립트 종료는 sys.exit 로 처리함
        sys.exit(2)
    print("\n".join(summarize(sys.argv[1])))
