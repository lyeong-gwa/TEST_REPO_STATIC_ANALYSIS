"""회원 테이블 접근."""
from boardapp.models import Member

COLUMNS = "id, login_id, nickname, email, password_hash, role, active, created_at"


def to_member(row):
    """조회 결과 한 행을 회원 객체로 바꾼다."""
    data = dict(row)
    data["active"] = bool(data["active"])
    return Member(**data)


class MemberRepository:
    """members 테이블 조회와 변경."""

    def __init__(self, conn):
        """연결을 받아 둔다."""
        self.conn = conn

    def find_by_id(self, member_id):
        """아이디로 회원을 찾는다. 없으면 None."""
        row = self.conn.execute(f"SELECT {COLUMNS} FROM members WHERE id = ?", (member_id,)).fetchone()
        return to_member(row) if row else None

    def find_by_login_id(self, login_id):
        """로그인 아이디로 회원을 찾는다. 없으면 None."""
        row = self.conn.execute(f"SELECT {COLUMNS} FROM members WHERE login_id = ?", (login_id,)).fetchone()
        return to_member(row) if row else None

    def exists_login_id(self, login_id):
        """같은 로그인 아이디가 이미 있는지 확인한다."""
        row = self.conn.execute("SELECT COUNT(*) FROM members WHERE login_id = ?", (login_id,)).fetchone()
        return row[0] > 0

    def insert(self, member):
        """회원을 저장하고 새 아이디를 돌려준다."""
        cur = self.conn.execute(
            "INSERT INTO members (login_id, nickname, email, password_hash, role, active, created_at)"
            " VALUES (?, ?, ?, ?, ?, ?, ?)",
            (member.login_id, member.nickname, member.email, member.password_hash, member.role,
             int(member.active), member.created_at),
        )
        self.conn.commit()
        return cur.lastrowid

    def update_profile(self, member_id, nickname, email):
        """별명과 이메일을 바꾼다."""
        self.conn.execute("UPDATE members SET nickname = ?, email = ? WHERE id = ?", (nickname, email, member_id))
        self.conn.commit()

    def set_active(self, member_id, active):
        """활성 여부를 바꾼다."""
        self.conn.execute("UPDATE members SET active = ? WHERE id = ?", (int(active), member_id))
        self.conn.commit()

    def find_all(self):
        """모든 회원을 가입 순서로 돌려준다."""
        rows = self.conn.execute(f"SELECT {COLUMNS} FROM members ORDER BY id").fetchall()
        return [to_member(r) for r in rows]
