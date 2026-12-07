"""요약 처리: 발송기 계층, 보드, 순회, 소멸 처리."""
# [GoodCode][MOD-05] 필요한 이름만 명시적으로 import 함
from boardapp.support.paging import page_count

CLOSED = []


def mail_digest_pages(total):
    """요약 전체 건수로 목록 페이지 수를 계산한다."""
    return page_count(total, 10)


class DigestMailer:
    """요약 메일 발송기."""

    def send(self, to):
        """수신자에게 보낼 본문을 만든다."""
        return "요약 메일: " + to


class DigestBulkMailer(DigestMailer):
    """묶음 요약 메일 발송기."""

    def send(self, to, cc="", bcc=""):
        """수신자, 참조, 숨은 참조를 붙여 본문을 만든다."""
        return "묶음 요약 메일: " + to + cc + bcc


class DigestBoard:
    """요약 보드의 행 목록."""

    def __init__(self, name):
        """보드 이름을 정하고 행 목록을 준비한다."""
        self.name = name
        # [GoodCode][OOP-22] 재정의 가능한 메서드를 호출하지 않고 직접 초기화함
        self.rows = []

    def setup(self):
        """행 목록을 비운다."""
        self.rows = []


class DigestPinBoard(DigestBoard):
    """고정 요약 을 먼저 담는 보드."""

    def __init__(self, name):
        """상위 초기화 뒤에 고정 항목으로 시작한다."""
        DigestBoard.__init__(self, name)
        self.setup()

    def setup(self):
        """고정 항목 한 건으로 시작한다."""
        self.rows = [self.name + " 고정"]


class DigestLoader:
    """요약 을 하나씩 내보내는 로더."""

    # [GoodCode][OOP-41] yield 를 일반 메서드로 분리함
    def __init__(self, rows):
        """항목을 보관한다."""
        self.rows = rows

    def load(self):
        """항목을 하나씩 내보낸다."""
        for row in self.rows:
            yield row


# [GoodCode][OOP-42] __next__ 를 구현해 이터레이터 규약을 충족함
class DigestCursor:
    """요약 목록의 읽기 위치."""

    def __init__(self, rows):
        """대상 목록과 읽기 위치를 준비한다."""
        self.rows = rows
        self.pos = 0

    def __iter__(self):
        """자기 자신을 돌려준다."""
        return self

    def __next__(self):
        """다음 항목을 돌려준다."""
        if self.pos >= len(self.rows):
            raise StopIteration
        self.pos += 1
        return self.rows[self.pos - 1]


class DigestList:
    """요약 목록."""

    def __init__(self, rows):
        """항목을 보관한다."""
        self.rows = rows

    def __iter__(self):
        """읽기 위치 객체를 돌려준다."""
        return DigestCursor(self.rows)


class DigestReader:
    """요약 을 순서대로 읽는 이터레이터."""

    def __init__(self, rows):
        """항목과 읽기 위치를 준비한다."""
        self.rows = list(rows)
        self.pos = 0

    # [GoodCode][OOP-43] self 를 반환함
    def __iter__(self):
        """자기 자신을 돌려준다."""
        return self

    def __next__(self):
        """다음 항목을 돌려준다."""
        if self.pos >= len(self.rows):
            raise StopIteration
        self.pos += 1
        return self.rows[self.pos - 1]


class DigestFiles:
    """요약 첨부 파일 정리."""

    def __del__(self):
        """파일 정리를 기록한다."""
        CLOSED.append("files")
        super().__del__()


class DigestConn:
    """요약 연결 정리."""

    def __del__(self):
        """연결 정리를 기록한다."""
        CLOSED.append("conn")


# [GoodCode][OOP-44] super() 로 상속 체인 전체의 __del__ 을 호출함
class DigestCleaner(DigestFiles, DigestConn):
    """요약 정리기."""

    def __del__(self):
        """상속 체인 전체의 정리를 호출한다."""
        super().__del__()


class DigestWriter:
    """요약 작성자 정보."""

    def __init__(self):
        """작성자를 정한다."""
        self.writer = "작성자"
        super().__init__()


class DigestKind:
    """요약 분류 정보."""

    def __init__(self):
        """분류를 정한다."""
        self.kind = "일반"


# [GoodCode][OOP-45] super() 로 상속 체인 전체의 __init__ 을 호출함
class DigestEntry(DigestWriter, DigestKind):
    """작성자와 분류를 가진 요약 항목."""

    def __init__(self):
        """상속 체인 전체를 초기화한다."""
        super().__init__()


class DigestKey:
    """요약 식별 키."""

    def __init__(self, owner, number):
        """소유자와 번호를 정한다."""
        self.owner = owner
        self.number = number

    def __eq__(self, other):
        """소유자와 번호가 같으면 같은 키다."""
        return self.owner == other.owner and self.number == other.number


# [GoodCode][OOP-49] 추가한 속성까지 비교하도록 __eq__ 를 재정의함
class DigestPinKey(DigestKey):
    """고정 여부가 붙은 키."""

    def __init__(self, owner, number, pinned):
        """상위 키에 고정 여부를 더한다."""
        DigestKey.__init__(self, owner, number)
        self.pinned = pinned

    def __eq__(self, other):
        """고정 여부까지 같아야 같은 키다."""
        return DigestKey.__eq__(self, other) and self.pinned == other.pinned


class DigestConnection:
    """요약 연결."""

    def __del__(self):
        """연결 정리를 기록한다."""
        CLOSED.append("connection")


class DigestBoardSession(DigestConnection):
    """게시판 쪽 요약 세션."""

    def __del__(self):
        """상위 연결을 정리한다."""
        super().__del__()


class DigestMemberSession(DigestConnection):
    """회원 쪽 요약 세션."""

    def __del__(self):
        """상위 연결을 정리한다."""
        super().__del__()


class DigestPortalSession(DigestBoardSession, DigestMemberSession):
    """게시판과 회원 세션을 함께 쓰는 요약 세션."""

    # [GoodCode][OOP-46] super() 로 MRO 에 따라 한 번씩만 호출함
    def __del__(self):
        """상속 체인을 따라 정리한다."""
        super().__del__()


class DigestAccount:
    """요약 계정."""

    def __init__(self):
        """이력을 준비한다."""
        self.logs = []


class DigestBoardAccount(DigestAccount):
    """게시판 쪽 요약 계정."""

    def __init__(self):
        """상위 계정을 초기화한다."""
        super().__init__()


class DigestMemberAccount(DigestAccount):
    """회원 쪽 요약 계정."""

    def __init__(self):
        """상위 계정을 초기화한다."""
        super().__init__()


class DigestPortalAccount(DigestBoardAccount, DigestMemberAccount):
    """게시판과 회원 계정을 함께 쓰는 요약 계정."""

    # [GoodCode][OOP-47] super() 로 MRO 에 따라 한 번씩만 호출함
    def __init__(self):
        """상속 체인을 따라 초기화한다."""
        super().__init__()


class DigestLevel:
    """요약 등급 디스크립터."""

    def __init__(self, name):
        """저장할 속성 이름을 정한다."""
        self.name = name

    def __get__(self, instance, owner):
        """저장된 등급을 돌려준다."""
        return instance.__dict__[self.name]

    def __set__(self, instance, value):
        """등급을 저장한다."""
        # [GoodCode][OOP-50] 대상 인스턴스에 값을 저장함
        instance.__dict__[self.name] = value


class DigestHolder:
    """요약 등급을 가진 보유자."""

    level = DigestLevel("level")

    def __init__(self, name):
        """보유자 이름을 정한다."""
        self.name = name

    @classmethod
    # [GoodCode][STY-23] 첫 매개변수명을 cls 로 바꿈
    def create(cls, name):
        """이름으로 보유자를 만든다."""
        return cls(name)

    # [GoodCode][STY-23] 첫 매개변수명을 self 로 바꿈
    def get_name(self):
        """보유자 이름을 돌려준다."""
        return self.name


class DigestSession:
    """요약 작업 세션."""

    def __init__(self, files, conn, log):
        """정리할 파일, 연결, 로그를 받는다."""
        self.files = files
        self.conn = conn
        self.log = log

    # [GoodCode][OOP-48] 정리 로직을 close() 로 분리하고 소멸자는 호출만 함
    def close(self):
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

    def __del__(self):
        """정리 메서드를 호출한다."""
        self.close()


UNSAFE = (DigestLoader, DigestList)


def mail_digest_overview():
    """요약 클래스들을 한 번씩 써 보고 결과를 모은다."""
    board = DigestPinBoard("mail_digest")
    reader = DigestReader(["a", "b"])
    key = DigestPinKey("kim", 1, True)
    holder = DigestHolder.create("kim")
    holder.level = 3
    result = {
        "mail": DigestMailer().send("kim"),
        "mailers": [DigestMailer, DigestBulkMailer],
        "rows": board.rows,
        "read": list(reader),
        "same": key == DigestPinKey("kim", 1, True),
        "name": holder.get_name(),
        "level": holder.level,
        "entry": DigestEntry().writer,
        "accounts": len(DigestPortalAccount().logs),
        "sessions": len(DigestSession(["a.tmp"], True, "x.log").files),
        "cleaners": [DigestCleaner, DigestPortalSession],
    }
    return result
