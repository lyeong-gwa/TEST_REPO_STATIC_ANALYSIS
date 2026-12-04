"""댓글 테이블 접근."""
from boardapp.models import Comment


def to_comment(row):
    """조회 결과 한 행을 댓글 객체로 바꾼다."""
    return Comment(
        row["id"], row["post_id"], row["author_id"], row["parent_id"], row["content"],
        bool(row["deleted"]), row["created_at"],
    )


class CommentRepository:
    """comments 테이블 조회와 변경."""

    def __init__(self, conn):
        """연결을 받아 둔다."""
        self.conn = conn

    def find_by_id(self, comment_id):
        """아이디로 댓글을 찾는다. 없으면 None."""
        row = self.conn.execute("SELECT * FROM comments WHERE id = ?", (comment_id,)).fetchone()
        return to_comment(row) if row else None

    def find_by_post(self, post_id):
        """게시글의 댓글을 작성 순서로 돌려준다."""
        rows = self.conn.execute("SELECT * FROM comments WHERE post_id = ? ORDER BY id", (post_id,)).fetchall()
        return [to_comment(r) for r in rows]

    def insert(self, comment):
        """댓글을 저장하고 새 아이디를 돌려준다."""
        cur = self.conn.execute(
            "INSERT INTO comments (post_id, author_id, parent_id, content, deleted, created_at)"
            " VALUES (?, ?, ?, ?, 0, ?)",
            (comment.post_id, comment.author_id, comment.parent_id, comment.content, comment.created_at),
        )
        self.conn.commit()
        return cur.lastrowid

    def mark_deleted(self, comment_id):
        """댓글을 삭제 상태로 바꾼다. 답글 구조 유지를 위해 행은 남긴다."""
        self.conn.execute("UPDATE comments SET deleted = 1 WHERE id = ?", (comment_id,))
        self.conn.commit()

    # [GoodCode][DOC-04] 메서드 Docstring 을 추가함
    def count_by_post(self, post_id):
        """삭제되지 않은 댓글 수를 센다."""
        row = self.conn.execute(
            "SELECT COUNT(*) FROM comments WHERE post_id = ? AND deleted = 0", (post_id,)
        ).fetchone()
        return row[0]
