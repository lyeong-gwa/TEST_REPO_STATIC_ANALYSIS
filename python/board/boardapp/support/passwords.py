"""비밀번호 해시 도우미 (솔트를 붙인 PBKDF2-SHA256)."""
import hashlib
import hmac
import secrets

# [GoodCode][DOC-03] 태그를 지우고 설정값의 의미만 남김
ITERATIONS = 1000  # 시드 데이터와 같은 반복 횟수
SCHEME = "pbkdf2"


class PasswordHasher:
    """비밀번호를 해시하고 검증한다."""

    # [GoodCode][OOP-16] 필드 이름을 용도에 맞게 바꿈
    shared_instance = None

    def __init__(self, iterations=ITERATIONS):
        """반복 횟수를 정한다."""
        self.iterations = iterations

    @classmethod
    def instance(cls):
        """애플리케이션 전체에서 같이 쓰는 인스턴스를 돌려준다."""
        if cls.shared_instance is None:
            # [GoodCode][OOP-16] 용도에 맞게 바꾼 필드 이름으로 대입함
            cls.shared_instance = cls()
        return cls.shared_instance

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
