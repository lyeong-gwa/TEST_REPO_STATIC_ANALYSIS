"""회원 가입, 로그인, 정보 변경."""
from boardapp.errors import DuplicateError, InvalidInputError, NotFoundError, UnauthorizedError
from boardapp.models import Member, MemberRole
from boardapp.repository.members import MemberRepository
from boardapp.support.dates import now_text
from boardapp.support.passwords import PasswordHasher
from boardapp.support.text import is_blank, is_valid_email, is_valid_login_id, normalize_spaces

NICKNAME_MAX = 20
PASSWORD_MIN = 8


def join_problems(login_id, nickname, email, password):
    """가입 입력값에서 잘못된 필드 이름 목록을 만든다."""
    problems = []
    if not is_valid_login_id(login_id):
        problems.append("login_id")
    if is_blank(nickname) or len(nickname) > NICKNAME_MAX:
        problems.append("nickname")
    if not is_valid_email(email):
        problems.append("email")
    if len(password) < PASSWORD_MIN:
        problems.append("password")
    return problems


class MemberService:
    """회원 관련 업무 규칙."""

    def __init__(self, conn, hasher=None):
        """저장소와 비밀번호 해시 도우미를 준비한다."""
        self.members = MemberRepository(conn)
        self.hasher = hasher or PasswordHasher.instance()

    def join(self, payload):
        """새 회원을 등록한다."""
        login_id = str(payload.get("login_id", "")).strip()
        nickname = normalize_spaces(str(payload.get("nickname", "")))
        email = str(payload.get("email", "")).strip()
        password = str(payload.get("password", ""))
        problems = join_problems(login_id, nickname, email, password)
        if problems:
            raise InvalidInputError("입력값을 확인해 주세요", problems)
        if self.members.exists_login_id(login_id):
            raise DuplicateError("이미 사용 중인 아이디입니다", login_id)
        member = Member(0, login_id, nickname, email, self.hasher.hash(password), MemberRole.USER.value, True, now_text())
        member.id = self.members.insert(member)
        return member

    def authenticate(self, login_id, password):
        """아이디와 비밀번호를 확인하고 회원을 돌려준다."""
        member = self.members.find_by_login_id(login_id)
        if member is None or not member.active or not self.hasher.verify(password, member.password_hash):
            raise UnauthorizedError("아이디 또는 비밀번호가 올바르지 않습니다")
        return member

    def find(self, member_id):
        """회원을 찾는다. 없으면 None."""
        return self.members.find_by_id(member_id)

    def get(self, member_id):
        """회원을 찾는다. 없으면 NotFoundError."""
        member = self.members.find_by_id(member_id)
        if member is None:
            raise NotFoundError("회원을 찾을 수 없습니다", member_id)
        return member

    def update_profile(self, member_id, payload):
        """별명과 이메일을 바꾼다. 주지 않은 값은 그대로 둔다."""
        member = self.get(member_id)
        nickname = normalize_spaces(str(payload.get("nickname", member.nickname)))
        email = str(payload.get("email", member.email)).strip()
        # [BadCode][STY-06] 변수를 자기 자신에게 다시 할당함
        nickname = nickname
        if is_blank(nickname) or len(nickname) > NICKNAME_MAX or not is_valid_email(email):
            raise InvalidInputError("별명 또는 이메일 형식이 올바르지 않습니다")
        self.members.update_profile(member.id, nickname, email)
        member.nickname = nickname
        member.email = email
        return member

    def deactivate(self, member_id):
        """회원을 비활성화한다. 관리자는 비활성화할 수 없다."""
        member = self.get(member_id)
        if member.is_admin():
            raise InvalidInputError("관리자 계정은 비활성화할 수 없습니다")
        self.members.set_active(member.id, False)
        member.active = False
        return member

    def active_member_ids(self):
        """활성 회원 아이디 목록을 돌려준다."""
        return [m.id for m in self.members.find_all() if m.active]
