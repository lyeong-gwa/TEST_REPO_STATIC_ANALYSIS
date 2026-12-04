"""활성 회원 목록을 CSV 로 내보내는 운영 스크립트.

사용법은 python scripts/export_members.py <sqlite 파일> <출력 CSV> 이다.
"""
import csv
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent))

from boardapp.db import connect
from boardapp.repository.members import MemberRepository
from boardapp.support.text import mask_email

USAGE = "usage: export_members.py DATABASE OUTPUT_CSV"


def export(database, output):
    """활성 회원을 이메일을 가린 채로 CSV 에 쓴다."""
    conn = connect(database)
    try:
        members = [m for m in MemberRepository(conn).find_all() if m.active]
    finally:
        conn.close()
    with open(output, "w", newline="", encoding="utf-8") as handle:
        writer = csv.writer(handle)
        writer.writerow(["id", "login_id", "nickname", "email", "role", "created_at"])
        for member in members:
            writer.writerow([member.id, member.login_id, member.nickname, mask_email(member.email),
                             member.role, member.created_at])
    return len(members)


if __name__ == "__main__":
    if len(sys.argv) < 3:
        print(USAGE)
        # [GoodCode][CTL-18] 스크립트 종료는 sys.exit 로 처리함
        sys.exit(2)
    print(f"{export(sys.argv[1], sys.argv[2])} member(s) exported")
