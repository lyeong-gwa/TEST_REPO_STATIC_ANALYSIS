"""비밀번호 해시 도우미 (솔트를 붙인 PBKDF2-SHA256)."""
import hashlib
import hmac
import secrets

# [BadCode][DOC-03] 수정 필요 태그가 운영 소스에 남아 있음
ITERATIONS = 1000  # FIXME 운영 반영 전에 반복 횟수를 올려야 함
SCHEME = "pbkdf2"


class PasswordHasher:
    """비밀번호를 해시하고 검증한다."""

    # [BadCode][OOP-16] 클래스 필드 이름이 클래스 이름과 같음
    PasswordHasher = None

    def __init__(self, iterations=ITERATIONS):
        """반복 횟수를 정한다."""
        self.iterations = iterations

    @classmethod
    def instance(cls):
        """애플리케이션 전체에서 같이 쓰는 인스턴스를 돌려준다."""
        if cls.PasswordHasher is None:
            # [BadCode][OOP-16] 클래스 이름과 같은 이름의 필드에 값을 대입함
            cls.PasswordHasher = cls()
        return cls.PasswordHasher

    def _digest(self, raw_password, salt, iterations):
        """주어진 솔트와 반복 횟수로 해시값을 계산한다."""
        return hashlib.pbkdf2_hmac("sha256", raw_password.encode("utf-8"), salt.encode("utf-8"), iterations).hex()

    def hash(self, raw_password):
        """새 솔트로 비밀번호를 해시해 저장 형식 문자열을 만든다."""
        salt = secrets.token_hex(4)
        digest = self._digest(raw_password, salt, self.iterations)
        return f"{SCHEME}${self.iterations}${salt}${digest}"

    def verify(self, raw_password, stored):
        """저장된 해시와 비밀번호가 일치하는지 확인한다."""
        parts = stored.split("$")
        matched = False
        if len(parts) == 4 and parts[0] == SCHEME and parts[1].isdigit():
            digest = self._digest(raw_password, parts[2], int(parts[1]))
            matched = hmac.compare_digest(digest, parts[3])
        return matched
