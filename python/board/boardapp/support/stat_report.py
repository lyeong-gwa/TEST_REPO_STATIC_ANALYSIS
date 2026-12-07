"""통계 목록 보조: 이름 모으기, 조회, 형식 문자열, 안내 문구."""
from types import SimpleNamespace


def stat_report_names(single):
    """통계 이름을 한 건 또는 여러 건으로 돌려준다."""
    names = ["a.txt", "b.txt"]
    if single:
        names = "a.txt"
    return names


def stat_report_listing(single):
    """통계 이름을 한 줄씩 목록으로 만든다."""
    names = stat_report_names(single)
    listing = []
    # [BadCode][TYP-17] 문자열이면 글자 단위로, 리스트면 항목 단위로 반복됨
    for name in names:
        listing.append(name)
    return listing


def stat_report_handlers(rows):
    """통계 항목마다 값을 돌려주는 처리기를 만든다."""
    handlers = []
    for row in rows:
        # [BadCode][FUN-12] 반복 변수 row 를 캡처한 람다를 리스트에 저장함
        handlers.append(lambda: row)
    return handlers


class StatBox:
    """통계 항목을 담는 상자."""

    def __init__(self):
        """기본 항목을 담는다."""
        self.items = ["a.txt", "b.txt"]


def stat_report_has(name):
    """상자에 이름이 들어 있는지 확인한다."""
    box = StatBox()
    # [BadCode][TYP-18] StatBox 는 in 검사를 지원하지 않음
    found = name in box
    return found


def stat_report_read():
    """통계 한 건의 이름, 수, 종류를 읽는다."""
    # [BadCode][DCL-12] 변수 2개에 값 3개를 대입함
    name, count = ("a.txt", 3, "pdf")
    result = (name, count)
    return result


# [BadCode][FUN-13] 못 찾으면 암시적으로 None 이 반환됨
def stat_report_find(rows, name):
    """통계 목록에서 이름이 같은 항목을 찾는다."""
    for row in rows:
        if row == name:
            return row


# [BadCode][FUN-14] 길이가 다른 튜플을 함께 반환함
def stat_report_parse(text):
    """통계 문자열을 이름, 수, 종류로 나눈다."""
    if text:
        parsed = ("a.txt", 1, "pdf")
    else:
        parsed = ("none", 0)
    return parsed


def stat_report_add(item, rows=[]):
    """통계 목록에 항목을 더한다."""
    # [BadCode][FUN-15] 기본값으로 쓰는 리스트를 직접 수정함 (호출 간 공유됨)
    rows.append(item)
    return rows


def stat_report_status(rows):
    """통계 목록이 있으면 완료 상태를 돌려준다."""
    status = "READY"
    if rows:
        # [BadCode][API-23] locals() 딕셔너리를 수정함 (지역 변수에는 반영되지 않음)
        locals()["status"] = "DONE"
    return status


def stat_report_price(unit, count):
    """통계 단가와 수량으로 금액을 계산한다."""
    # [BadCode][DCL-09] 계산한 값을 쓰기 전에 아래에서 다시 대입됨
    price = unit * count
    price = unit
    return price


def stat_report_titles_with_owner(rows):
    """통계 항목, 하위 항목, 그리고 항목 소유자의 제목을 모은다."""
    titles = []
    for row in rows:
        # [BadCode][CTL-24] 안쪽 반복문이 바깥 변수를 덮어쓴 뒤 아래에서 다시 사용함
        for row in row.children:
            titles.append(row.title)
        titles.append(row.title)
    return titles


def stat_report_pages():
    """통계 쪽 번호 목록을 만든다."""
    total = 5
    pages = []
    # [BadCode][TYP-19] 정수는 반복할 수 없음
    for page in total:
        pages.append(page)
    return pages


def stat_report_message(row_id, row_name):
    """통계 안내 문구를 만든다."""
    # [BadCode][STR-21] 이름 지정 형식에 튜플(비매핑)을 전달함
    message = "통계 %(name)s (%(id)s)" % (row_id, row_name)
    return message


def stat_report_discount(number, rate):
    """통계 할인 안내 문구를 만든다."""
    # [BadCode][STR-22] 끝의 단독 % 는 올바른 변환 문자가 아님
    message = "통계 번호 %d 할인율 %d%" % (number, rate)
    return message


def stat_report_summary(title, writer, count):
    """통계 요약 문구를 만든다."""
    # [BadCode][STR-23] 지정자 3개에 값이 2개뿐임
    message = "제목 %s 작성자 %s 수 %d" % (title, writer)
    return message


def stat_report_save(rows, item):
    """통계 목록에 항목을 저장한다."""
    rows.append(item)


def stat_report_register(rows, item):
    """항목을 저장하고 저장 결과를 돌려준다."""
    # [BadCode][FUN-08] 항상 None 을 반환하는 함수의 결과를 사용함
    saved = stat_report_save(rows, item)
    return saved


class StatStore:
    """통계 저장소의 기본 틀."""

    def save(self, name):
        """이름으로 저장한다. 하위 클래스가 구현한다."""
        # [BadCode][EXC-17] NotImplemented 는 예외가 아님
        raise NotImplemented("save 를 구현해야 합니다")


class StatMemoryStore(StatStore):
    """메모리에 저장하는 통계 저장소."""

    def __init__(self):
        """저장된 이름 목록을 준비한다."""
        self.names = []

    def save(self, name):
        """이름을 목록에 저장한다."""
        self.names.append(name)
        return len(self.names)

UNSAFE = (stat_report_has, stat_report_read, stat_report_pages, stat_report_message, stat_report_discount, stat_report_summary)


def stat_report_overview():
    """보조 함수들을 한 번씩 써 보고 결과를 모은다."""
    child = SimpleNamespace(title="하위", children=[])
    parent = SimpleNamespace(title="상위", children=[child])
    rows = []
    store = StatMemoryStore()
    result = {
        "listing": stat_report_listing(False),
        "handlers": len(stat_report_handlers(["a", "b"])),
        "find": stat_report_find(["a", "b"], "b"),
        "parse": stat_report_parse(""),
        "add": len(stat_report_add("a.txt", [])),
        "status": stat_report_status([1]),
        "price": stat_report_price(100, 2),
        "owner_titles": stat_report_titles_with_owner([parent]),
        "register": stat_report_register(rows, "a.txt"),
        "stored": store.save("a.txt"),
    }
    return result


# [BadCode][API-01] import 시점에 실행되는 모듈 수준 print
print("통계 모듈 로딩 완료")
