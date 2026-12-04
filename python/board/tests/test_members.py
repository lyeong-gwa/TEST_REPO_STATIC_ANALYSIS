"""회원 서비스 테스트."""
import pytest

from boardapp.errors import DuplicateError, InvalidInputError, UnauthorizedError
from boardapp.service.members import MemberService

JOIN = {"login_id": "newbie", "nickname": "새내기", "email": "newbie@example.com", "password": "password1!"}


def test_join_and_authenticate(conn):
    """가입한 회원으로 로그인할 수 있다."""
    service = MemberService(conn)
    member = service.join(JOIN)
    assert member.id > 3
    assert service.authenticate("newbie", "password1!").id == member.id


def test_join_rejects_duplicate_and_invalid(conn):
    """중복 아이디와 잘못된 입력은 거부한다."""
    service = MemberService(conn)
    with pytest.raises(DuplicateError):
        service.join(dict(JOIN, login_id="user1"))
    with pytest.raises(InvalidInputError) as info:
        service.join({"login_id": "x", "nickname": "", "email": "bad", "password": "short"})
    assert info.value.detail == ["login_id", "nickname", "email", "password"]


def test_authenticate_failure(conn):
    """비밀번호가 틀리면 인증 오류."""
    with pytest.raises(UnauthorizedError):
        MemberService(conn).authenticate("user1", "wrong-password")


def test_update_profile(conn):
    """별명과 이메일 변경."""
    service = MemberService(conn)
    member = service.update_profile(2, {"nickname": "  철수  ", "email": "cs@example.com"})
    assert member.nickname == "철수"
    assert service.get(2).email == "cs@example.com"
    with pytest.raises(InvalidInputError):
        service.update_profile(2, {"email": "no-at-sign"})


def test_deactivate(conn):
    """일반 회원은 비활성화되고 관리자는 거부된다."""
    service = MemberService(conn)
    assert not service.deactivate(3).active
    assert 3 not in service.active_member_ids()
    with pytest.raises(InvalidInputError):
        service.deactivate(1)
