"""첨부파일 테이블 접근."""
from boardapp.models import Attachment


def to_attachment(row):
    """조회 결과 한 행을 첨부파일 객체로 바꾼다."""
    return Attachment(**dict(row))


class AttachmentRepository:
    """attachments 테이블 조회와 변경."""

    def __init__(self, conn):
        """연결을 받아 둔다."""
        self.conn = conn

    def insert(self, attachment):
        """첨부파일 메타데이터를 저장하고 새 아이디를 돌려준다."""
        cur = self.conn.execute(
            "INSERT INTO attachments (post_id, original_name, stored_name, size_bytes, content_type, created_at)"
            " VALUES (?, ?, ?, ?, ?, ?)",
            (attachment.post_id, attachment.original_name, attachment.stored_name, attachment.size_bytes,
             attachment.content_type, attachment.created_at),
        )
        self.conn.commit()
        return cur.lastrowid

    def find_by_id(self, attachment_id):
        """아이디로 첨부파일을 찾는다. 없으면 None."""
        row = self.conn.execute("SELECT * FROM attachments WHERE id = ?", (attachment_id,)).fetchone()
        return to_attachment(row) if row else None

    def find_by_post(self, post_id):
        """게시글의 첨부파일 목록을 돌려준다."""
        rows = self.conn.execute("SELECT * FROM attachments WHERE post_id = ? ORDER BY id", (post_id,)).fetchall()
        return [to_attachment(r) for r in rows]

    def delete(self, attachment_id):
        """첨부파일 메타데이터를 지운다."""
        self.conn.execute("DELETE FROM attachments WHERE id = ?", (attachment_id,))
        self.conn.commit()

    def all_stored_names(self):
        """저장소에 있어야 하는 파일 이름 집합을 돌려준다."""
        rows = self.conn.execute("SELECT stored_name FROM attachments").fetchall()
        return {r[0] for r in rows}
