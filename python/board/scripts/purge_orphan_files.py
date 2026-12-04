"""업로드 폴더에서 DB 에 기록되지 않은 첨부파일을 지우는 운영 스크립트.

사용법은 python scripts/purge_orphan_files.py <sqlite 파일> <업로드 폴더> [--dry-run] 이다.
"""
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent))

from boardapp.db import connect
from boardapp.repository.attachments import AttachmentRepository

USAGE = "usage: purge_orphan_files.py DATABASE UPLOAD_DIR [--dry-run]"


def find_orphans(database, upload_dir):
    """DB 에 없는 저장 파일 경로 목록을 만든다."""
    conn = connect(database)
    try:
        known = AttachmentRepository(conn).all_stored_names()
    finally:
        conn.close()
    return sorted(p for p in Path(upload_dir).iterdir() if p.is_file() and p.name not in known)


def main(argv):
    """고아 파일을 찾아 지우거나 목록만 출력한다."""
    dry_run = "--dry-run" in argv
    orphans = find_orphans(argv[1], argv[2])
    for path in orphans:
        print(path)
        if not dry_run:
            path.unlink()
    print(f"{len(orphans)} orphan file(s)")


if __name__ == "__main__":
    if len(sys.argv) < 3:
        print(USAGE)
        # [GoodCode][CTL-18] 스크립트 종료는 sys.exit 로 처리함
        sys.exit(2)
    main(sys.argv)
