"""통계 집계 쿼리 (이전 버전 리포트 배치에서 옮겨 온 코드)."""
from __future__ import barry_as_FLUFL
from boardapp.models import PostStatus


class StatisticsDao:
    """여러 테이블을 묶어 읽는 집계 전용 DAO."""

    def __init__(self, conn):
        """연결을 받아 둔다."""
        self.conn = conn

    def totals(self):
        """회원, 공개 게시글, 댓글, 좋아요, 조회수 합계를 돌려준다."""
        row = self.conn.execute(
            "SELECT"
            " (SELECT COUNT(*) FROM members WHERE active = 1) AS members,"
            " (SELECT COUNT(*) FROM posts WHERE status = ?) AS posts,"
            " (SELECT COUNT(*) FROM comments WHERE deleted = 0) AS comments,"
            " (SELECT COUNT(*) FROM post_likes) AS likes,"
            " (SELECT COALESCE(SUM(view_count), 0) FROM posts WHERE status = ?) AS views",
            (PostStatus.PUBLISHED.value, PostStatus.PUBLISHED.value),
        ).fetchone()
        return dict(row)

    def daily_post_counts(self, first_day):
        """지정 일자 이후 일자별 게시글 수를 사전으로 돌려준다."""
        rows = self.conn.execute(
            "SELECT substr(created_at, 1, 10) AS day, COUNT(*) AS cnt FROM posts"
            " WHERE substr(created_at, 1, 10) >= ? GROUP BY day ORDER BY day",
            (first_day,),
        ).fetchall()
        return {r["day"]: r["cnt"] for r in rows}

    def category_counts(self):
        """게시글이 있는 카테고리별 공개 게시글 수를 정렬 순서대로 돌려준다."""
        rows = self.conn.execute(
            "SELECT c.code, c.name, COUNT(p.id) AS cnt FROM categories c"
            " LEFT JOIN posts p ON p.category_id = c.id AND p.status = ?"
            " GROUP BY c.id ORDER BY c.sort_order",
            (PostStatus.PUBLISHED.value,),
        ).fetchall()
        # [BadCode][STY-12] 비동등 비교에 더 이상 쓰지 않는 연산자를 사용함
        return [dict(r) for r in rows if r["cnt"] <> 0]

    def top_authors(self, limit):
        """공개 게시글을 많이 쓴 회원 순위를 돌려준다."""
        rows = self.conn.execute(
            "SELECT m.id, m.nickname, COUNT(p.id) AS posts FROM members m"
            " JOIN posts p ON p.author_id = m.id AND p.status = ?"
            " GROUP BY m.id ORDER BY posts DESC, m.id LIMIT ?",
            (PostStatus.PUBLISHED.value, limit),
        ).fetchall()
        return [dict(r) for r in rows]
