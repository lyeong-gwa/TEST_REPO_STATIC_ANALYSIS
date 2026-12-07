"""회원 포인트 적립 장부."""
import logging

logger = logging.getLogger(__name__)


class PointBook:
    """적립 장부. with 문으로 열고 닫을 수 있다."""

    def __init__(self, entries):
        """적립 항목 목록을 받는다."""
        self.entries = entries
        self.opened = True

    def __enter__(self):
        """with 진입."""
        return self

    def __exit__(self, exc_type, exc, tb):
        """with 종료 시 장부를 닫는다."""
        self.close()

    def read(self):
        """적립 항목을 읽는다."""
        return list(self.entries)

    def close(self):
        """장부를 닫는다."""
        self.opened = False


def read_points(entries):
    """적립 내역을 읽는다."""
    with PointBook(entries) as book:
        rows = book.read()
    # [GoodCode][RES-06] with 문이 종료 시 자동으로 장부를 닫음
    logger.info("적립 내역 조회: %d 건", len(rows))
    return rows


class PointHistory:
    """적립 내역 목록."""

    def __init__(self, rows):
        """내역 목록을 받는다."""
        self.rows = rows

    def total(self):
        """적립 합계."""
        return sum(self.rows)

    # [GoodCode][OOP-51] 규정된 시그니처 __len__(self)
    def __len__(self):
        """내역 건수."""
        return len(self.rows)

    # [GoodCode][EXC-19] IndexError 를 발생시켜 반복, in 연산 규약을 지킴
    def __getitem__(self, index):
        """index 번째 내역."""
        if index >= len(self.rows):
            raise IndexError("내역 번호 오류: %d" % index)
        return self.rows[index]


class Account:
    """회원 계정 기본 정보."""

    def __init__(self, owner):
        """소유자를 받는다."""
        self.owner = owner


class PointAccount(Account):
    """포인트 계정."""

    def label(self):
        """표시용 이름."""
        return "포인트 계정 " + self.owner


class VipAccount(PointAccount):
    """우수 회원 포인트 계정."""

    def __init__(self, owner, bonus_rate):
        """소유자와 추가 적립률을 받는다."""
        # [GoodCode][OOP-52] 현재 클래스를 첫 인자로 전달
        super(VipAccount, self).__init__(owner)
        self.bonus_rate = bonus_rate
