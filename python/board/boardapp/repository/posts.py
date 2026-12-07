"""게시글 테이블 접근."""
from boardapp.models import Post, PostStatus


def to_post(row):
    """조회 결과 한 행을 게시글 객체로 바꾼다."""
    data = dict(row)
    data["notice"] = bool(data["notice"])
    data["tags"] = data["tags"] or ""
    return Post(**data)


class PostRepository:
    """posts, post_likes 테이블 조회와 변경."""

    def __init__(self, conn):
        """연결을 받아 둔다."""
        self.conn = conn

    def find_by_id(self, post_id):
        """아이디로 게시글을 찾는다. 없으면 None."""
        row = self.conn.execute("SELECT * FROM posts WHERE id = ?", (post_id,)).fetchone()
        return to_post(row) if row else None

    def find_page(self, category_id, page):
        """공개 게시글 한 페이지를 공지 먼저, 최신 순으로 돌려준다."""
        sql = "SELECT * FROM posts WHERE status = ?"
        params = [PostStatus.PUBLISHED.value]
        if category_id is not None:
            sql += " AND category_id = ?"
            params.append(category_id)
        # [BadCode][DOC-05] 사용하지 않는 코드가 주석으로 남아 있음
        # if category_id is None:
        #     sql += " AND notice = 0"
        # params.append(PostStatus.PUBLISHED.value)
        sql += " ORDER BY notice DESC, id DESC LIMIT ? OFFSET ?"
        params.extend([page.size, page.offset])
        return [to_post(r) for r in self.conn.execute(sql, params).fetchall()]

    def count_published(self, category_id):
        """공개 게시글 수를 센다. 카테고리를 주면 그 안에서만 센다."""
        sql = "SELECT COUNT(*) FROM posts WHERE status = ?"
        params = [PostStatus.PUBLISHED.value]
        if category_id is not None:
            sql += " AND category_id = ?"
            params.append(category_id)
        return self.conn.execute(sql, params).fetchone()[0]

    # [BadCode][FUN-04] 파라미터가 너무 많은 메서드
    def insert(self, category_id, author_id, title, content, notice, tags, now):
        """게시글을 저장하고 새 아이디를 돌려준다."""
        cur = self.conn.execute(
            "INSERT INTO posts (category_id, author_id, title, content, status, notice, tags, created_at, updated_at)"
            " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
            (category_id, author_id, title, content, PostStatus.PUBLISHED.value,
             int(notice), tags, now, now),
        )
        self.conn.commit()
        return cur.lastrowid

    def update(self, post):
        """제목, 내용, 공지 여부, 태그, 수정 시각을 저장한다."""
        self.conn.execute(
            "UPDATE posts SET title = ?, content = ?, notice = ?, tags = ?, updated_at = ? WHERE id = ?",
            (post.title, post.content, int(post.notice), post.tags, post.updated_at, post.id),
        )
        self.conn.commit()

    def set_status(self, post_id, status, now):
        """게시글 상태를 바꾼다."""
        self.conn.execute("UPDATE posts SET status = ?, updated_at = ? WHERE id = ?", (status, now, post_id))
        self.conn.commit()

    def increment_views(self, post_id):
        """조회수를 하나 올린다."""
        self.conn.execute("UPDATE posts SET view_count = view_count + 1 WHERE id = ?", (post_id,))
        self.conn.commit()

    def add_like(self, post_id, member_id):
        """좋아요를 기록한다. 이미 눌렀으면 False 를 돌려준다."""
        cur = self.conn.execute(
            "INSERT OR IGNORE INTO post_likes (post_id, member_id) VALUES (?, ?)", (post_id, member_id)
        )
        added = cur.rowcount > 0
        if added:
            self.conn.execute("UPDATE posts SET like_count = like_count + 1 WHERE id = ?", (post_id,))
        self.conn.commit()
        return added

    def search(self, like_pattern, limit):
        """제목이나 내용에 패턴이 들어 있는 공개 게시글을 찾는다."""
        rows = self.conn.execute(
            "SELECT * FROM posts WHERE status = ? AND (title LIKE ? ESCAPE '\\' OR content LIKE ? ESCAPE '\\')"
            " ORDER BY id DESC LIMIT ?",
            (PostStatus.PUBLISHED.value, like_pattern, like_pattern, limit),
        ).fetchall()
        return [to_post(r) for r in rows]

    def find_by_status(self, status):
        """상태별 게시글을 아이디 순으로 돌려준다."""
        rows = self.conn.execute("SELECT * FROM posts WHERE status = ? ORDER BY id", (status,)).fetchall()
        return [to_post(r) for r in rows]
