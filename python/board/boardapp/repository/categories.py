"""카테고리 테이블 접근."""
from boardapp.models import Category


def to_category(row):
    """조회 결과 한 행을 카테고리 객체로 바꾼다."""
    return Category(row["id"], row["code"], row["name"], row["sort_order"], bool(row["writable"]))


class CategoryRepository:
    """categories 테이블 조회."""

    def __init__(self, conn):
        """연결을 받아 둔다."""
        self.conn = conn

    def find_all(self):
        """정렬 순서대로 모든 카테고리를 돌려준다."""
        rows = self.conn.execute("SELECT * FROM categories ORDER BY sort_order, id").fetchall()
        return [to_category(r) for r in rows]

    def find_by_code(self, code):
        """코드로 카테고리를 찾는다. 없으면 None."""
        row = self.conn.execute("SELECT * FROM categories WHERE code = ?", (code,)).fetchone()
        return to_category(row) if row else None

    def find_by_id(self, category_id):
        """아이디로 카테고리를 찾는다. 없으면 None."""
        row = self.conn.execute("SELECT * FROM categories WHERE id = ?", (category_id,)).fetchone()
        return to_category(row) if row else None
