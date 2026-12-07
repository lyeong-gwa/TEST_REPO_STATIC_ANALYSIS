"""배지 처리: 발송기 계층, 보드, 순회, 소멸 처리."""
# [BadCode][MOD-05] 공개 이름 목록(__all__)이 없는 모듈을 import * 로 가져옴
from boardapp.support.paging import *

CLOSED = []


def grade_badge_pages(total):
    """배지 전체 건수로 목록 페이지 수를 계산한다."""
    return page_count(total, 10)


class BadgeMailer:
    """배지 메일 발송기."""

    def send(self, to):
        """수신자에게 보낼 본문을 만든다."""
        return "배지 메일: " + to


class BadgeBulkMailer(BadgeMailer):
    """묶음 배지 메일 발송기."""

    # [BadCode][OOP-40] 재정의 메서드가 상위 메서드보다 필수 인자를 더 요구함
    def send(self, to, cc, bcc):
        """수신자, 참조, 숨은 참조를 붙여 본문을 만든다."""
        return "묶음 배지 메일: " + to + cc + bcc


class BadgeBoard:
    """배지 보드의 행 목록."""

    def __init__(self, name):
        """보드 이름을 정하고 행 목록을 준비한다."""
        self.name = name
        # [BadCode][OOP-22] __init__ 에서 하위 클래스가 재정의한 메서드를 호출함
        self.setup()

    def setup(self):
        """행 목록을 비운다."""
        self.rows = []


class BadgePinBoard(BadgeBoard):
    """고정 배지 을 먼저 담는 보드."""

    def setup(self):
        """고정 항목 한 건으로 시작한다."""
        self.rows = [self.name + " 고정"]


class BadgeLoader:
    """배지 을 하나씩 내보내는 로더."""

    # [BadCode][OOP-41] __init__ 안에 yield 가 있어 제너레이터가 됨
    def __init__(self, rows):
        """항목을 보관하고 하나씩 내보낸다."""
        self.rows = rows
        for row in rows:
            yield row


# [BadCode][OOP-42] __next__ 가 없는 클래스가 이터레이터로 반환됨
class BadgeCursor:
    """배지 목록의 읽기 위치."""

    def __init__(self, rows):
        """대상 목록을 보관한다."""
        self.rows = rows


class BadgeList:
    """배지 목록."""

    def __init__(self, rows):
        """항목을 보관한다."""
        self.rows = rows

    def __iter__(self):
        """읽기 위치 객체를 돌려준다."""
        return BadgeCursor(self.rows)


class BadgeReader:
    """배지 을 순서대로 읽는 이터레이터."""

    def __init__(self, rows):
        """항목과 읽기 위치를 준비한다."""
        self.rows = list(rows)
        self.pos = 0

    # [BadCode][OOP-43] __iter__ 가 self 대신 새 객체를 반환함
    def __iter__(self):
        """새 읽기 객체를 돌려준다."""
        return BadgeReader(self.rows)

    def __next__(self):
        """다음 항목을 돌려준다."""
        if self.pos >= len(self.rows):
            raise StopIteration
        self.pos += 1
        return self.rows[self.pos - 1]


class BadgeFiles:
    """배지 첨부 파일 정리."""

    def __del__(self):
        """파일 정리를 기록한다."""
        CLOSED.append("files")


class BadgeConn:
    """배지 연결 정리."""

    def __del__(self):
        """연결 정리를 기록한다."""
        CLOSED.append("conn")


# [BadCode][OOP-44] 두 상위 클래스 중 한쪽의 __del__ 만 호출함
class BadgeCleaner(BadgeFiles, BadgeConn):
    """배지 정리기."""

    def __del__(self):
        """파일 정리만 직접 호출한다."""
        BadgeFiles.__del__(self)


class BadgeWriter:
    """배지 작성자 정보."""

    def __init__(self):
        """작성자를 정한다."""
        self.writer = "작성자"


class BadgeKind:
    """배지 분류 정보."""

    def __init__(self):
        """분류를 정한다."""
        self.kind = "일반"


# [BadCode][OOP-45] 두 상위 클래스 중 한쪽의 __init__ 만 호출함
class BadgeEntry(BadgeWriter, BadgeKind):
    """작성자와 분류를 가진 배지 항목."""

    def __init__(self):
        """작성자 정보만 직접 초기화한다."""
        BadgeWriter.__init__(self)


class BadgeKey:
    """배지 식별 키."""

    def __init__(self, owner, number):
        """소유자와 번호를 정한다."""
        self.owner = owner
        self.number = number

    def __eq__(self, other):
        """소유자와 번호가 같으면 같은 키다."""
        return self.owner == other.owner and self.number == other.number


# [BadCode][OOP-49] 속성을 추가했지만 __eq__ 를 재정의하지 않음
class BadgePinKey(BadgeKey):
    """고정 여부가 붙은 키."""

    def __init__(self, owner, number, pinned):
        """상위 키에 고정 여부를 더한다."""
        BadgeKey.__init__(self, owner, number)
        self.pinned = pinned


class BadgeConnection:
    """배지 연결."""

    def __del__(self):
        """연결 정리를 기록한다."""
        CLOSED.append("connection")


class BadgeBoardSession(BadgeConnection):
    """게시판 쪽 배지 세션."""

    def __del__(self):
        """상위 연결을 정리한다."""
        super().__del__()


class BadgeMemberSession(BadgeConnection):
    """회원 쪽 배지 세션."""

    def __del__(self):
        """상위 연결을 정리한다."""
        super().__del__()


class BadgePortalSession(BadgeBoardSession, BadgeMemberSession):
    """게시판과 회원 세션을 함께 쓰는 배지 세션."""

    # [BadCode][OOP-46] 두 상위 클래스의 __del__ 을 직접 불러 공통 상위 __del__ 이 중복 실행됨
    def __del__(self):
        """두 세션을 각각 정리한다."""
        BadgeBoardSession.__del__(self)
        BadgeMemberSession.__del__(self)


class BadgeAccount:
    """배지 계정."""

    def __init__(self):
        """이력을 준비한다."""
        self.logs = []


class BadgeBoardAccount(BadgeAccount):
    """게시판 쪽 배지 계정."""

    def __init__(self):
        """상위 계정을 초기화한다."""
        super().__init__()


class BadgeMemberAccount(BadgeAccount):
    """회원 쪽 배지 계정."""

    def __init__(self):
        """상위 계정을 초기화한다."""
        super().__init__()


class BadgePortalAccount(BadgeBoardAccount, BadgeMemberAccount):
    """게시판과 회원 계정을 함께 쓰는 배지 계정."""

    # [BadCode][OOP-47] 두 상위 클래스의 __init__ 을 직접 불러 공통 상위 __init__ 이 중복 실행됨
    def __init__(self):
        """두 계정을 각각 초기화한다."""
        BadgeBoardAccount.__init__(self)
        BadgeMemberAccount.__init__(self)


class BadgeLevel:
    """배지 등급 디스크립터."""

    def __get__(self, instance, owner):
        """저장된 등급을 돌려준다."""
        return self.value

    def __set__(self, instance, value):
        """등급을 저장한다."""
        # [BadCode][OOP-50] 공유되는 디스크립터 객체 자체에 값을 저장함
        self.value = value


class BadgeHolder:
    """배지 등급을 가진 보유자."""

    level = BadgeLevel()

    def __init__(self, name):
        """보유자 이름을 정한다."""
        self.name = name

    @classmethod
    # [BadCode][STY-23] 클래스 메서드의 첫 매개변수명이 cls 가 아님
    def create(self, name):
        """이름으로 보유자를 만든다."""
        return self(name)

    # [BadCode][STY-23] 일반 메서드의 첫 매개변수명이 self 가 아님
    def get_name(this):
        """보유자 이름을 돌려준다."""
        return this.name


class BadgeSession:
    """배지 작업 세션."""

    def __init__(self, files, conn, log):
        """정리할 파일, 연결, 로그를 받는다."""
        self.files = files
        self.conn = conn
        self.log = log

    # [BadCode][OOP-48] 분기가 많은 복잡한 소멸자
    def __del__(self):
        """연결과 파일과 로그를 한꺼번에 정리한다."""
        if self.conn:
            CLOSED.append("conn")
        for name in self.files:
            if name.endswith(".tmp"):
                CLOSED.append("tmp")
            elif name.endswith(".bak"):
                CLOSED.append("bak")
        if self.log and self.log.endswith(".log"):
            CLOSED.append("log")


UNSAFE = (BadgeLoader, BadgeList)


def grade_badge_overview():
    """배지 클래스들을 한 번씩 써 보고 결과를 모은다."""
    board = BadgePinBoard("grade_badge")
    reader = BadgeReader(["a", "b"])
    key = BadgePinKey("kim", 1, True)
    holder = BadgeHolder.create("kim")
    holder.level = 3
    result = {
        "mail": BadgeMailer().send("kim"),
        "mailers": [BadgeMailer, BadgeBulkMailer],
        "rows": board.rows,
        "read": list(reader),
        "same": key == BadgePinKey("kim", 1, True),
        "name": holder.get_name(),
        "level": holder.level,
        "entry": BadgeEntry().writer,
        "accounts": len(BadgePortalAccount().logs),
        "sessions": len(BadgeSession(["a.tmp"], True, "x.log").files),
        "cleaners": [BadgeCleaner, BadgePortalSession],
    }
    return result
