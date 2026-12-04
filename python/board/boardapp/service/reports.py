"""관리자용 CSV 리포트."""
import csv
import io
import logging

logger = logging.getLogger(__name__)
CSV_HEADER = ["id", "category", "title", "author", "views", "likes", "created_at"]
FORMULA_PREFIXES = ("=", "+", "-", "@")
POST_ROWS_SQL = (
    "SELECT p.id, c.code AS category, p.title, m.nickname AS author, p.view_count, p.like_count, p.created_at"
    " FROM posts p JOIN categories c ON c.id = p.category_id JOIN members m ON m.id = p.author_id"
    " WHERE p.status = 'P' ORDER BY p.id"
)


def csv_safe(value):
    """스프레드시트 수식으로 해석될 수 있는 값 앞에 작은따옴표를 붙인다."""
    text = str(value)
    return "'" + text if text.startswith(FORMULA_PREFIXES) else text


class ReportService:
    """게시글 현황을 CSV 로 만든다."""

    def __init__(self, conn):
        """연결을 받아 둔다."""
        self.conn = conn

    # [GoodCode][FUN-04] 조회 결과 행 하나를 받아 파라미터를 줄임
    def build_row(self, row):
        """CSV 한 줄을 만든다."""
        return [row["id"], row["category"], csv_safe(row["title"]), csv_safe(row["author"]),
                row["view_count"], row["like_count"], row["created_at"]]

    def posts_csv(self):
        """공개 게시글 현황 CSV 문자열을 만든다."""
        rows = self.conn.execute(POST_ROWS_SQL).fetchall()
        buffer = io.StringIO()
        writer = csv.writer(buffer, lineterminator="\n")
        writer.writerow(CSV_HEADER)
        remaining = len(rows)
        for row in rows:
            writer.writerow(self.build_row(row["id"], row["category"], row["title"], row["author"],
                                           row["view_count"], row["like_count"], row["created_at"]))
            # [BadCode][STY-14] 파이썬에 없는 감소 연산자를 씀 (값이 바뀌지 않음)
            --remaining
        logger.info("게시글 CSV 생성 완료, 남은 건수 %d", remaining)
        return buffer.getvalue()
