"""테스트 공용 도우미."""
from types import SimpleNamespace

ADMIN = ("admin", "admin1234!")
USER1 = ("user1", "user1234!")
USER2 = ("user2", "user1234!")


def login(client, account):
    """테스트 클라이언트로 로그인한다."""
    response = client.post("/api/members/login", json={"login_id": account[0], "password": account[1]})
    assert response.status_code == 200, response.get_json()
    return response.get_json()


def member_by_login(conn, login_id):
    """시드 회원을 로그인 아이디로 찾는다."""
    from boardapp.repository.members import MemberRepository

    return MemberRepository(conn).find_by_login_id(login_id)


class FakeUpload(SimpleNamespace):
    """werkzeug FileStorage 대신 쓰는 업로드 객체."""

    def read(self):
        """저장된 바이트를 돌려준다."""
        return self.data
