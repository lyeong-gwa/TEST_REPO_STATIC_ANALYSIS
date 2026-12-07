"""검색 목록 보조: 이름 모으기, 조회, 형식 문자열, 안내 문구."""
from types import SimpleNamespace


def search_log_names(single):
    """검색 이름을 한 건 또는 여러 건으로 돌려준다."""
    names = ["a.txt", "b.txt"]
    if single:
        names = ["a.txt"]
    return names


def search_log_listing(single):
    """검색 이름을 한 줄씩 목록으로 만든다."""
    names = search_log_names(single)
    listing = []
    # [GoodCode][TYP-17] 위에서 항상 리스트만 돌려주므로 항목 단위로만 반복됨
    for name in names:
        listing.append(name)
    return listing


def search_log_handlers(rows):
    """검색 항목마다 값을 돌려주는 처리기를 만든다."""
    handlers = []
    for row in rows:
        # [GoodCode][FUN-12] 기본 인자로 현재 값을 고정함
        handlers.append(lambda current=row: current)
    return handlers


class SearchBox:
    """검색 항목을 담는 상자."""

    def __init__(self):
        """기본 항목을 담는다."""
        self.items = ["a.txt", "b.txt"]


def search_log_has(name):
    """상자에 이름이 들어 있는지 확인한다."""
    box = SearchBox()
    # [GoodCode][TYP-18] 컨테이너 속성에 대해 in 검사를 함
    found = name in box.items
    return found


def search_log_read():
    """검색 한 건의 이름, 수, 종류를 읽는다."""
    # [GoodCode][DCL-12] 변수와 값의 개수를 일치시킴
    name, count, kind = ("a.txt", 3, "pdf")
    result = (name, count, kind)
    return result


# [GoodCode][FUN-13] 찾은 값을 변수에 두고 한 곳에서 명시적으로 반환함
def search_log_find(rows, name):
    """검색 목록에서 이름이 같은 항목을 찾는다."""
    found = None
    for row in rows:
        if row == name:
            found = row
            break
    return found


# [GoodCode][FUN-14] 같은 길이의 튜플로 통일함
def search_log_parse(text):
    """검색 문자열을 이름, 수, 종류로 나눈다."""
    if text:
        parsed = ("a.txt", 1, "pdf")
    else:
        parsed = ("none", 0, None)
    return parsed


def search_log_add(item, rows=None):
    """검색 목록에 항목을 더한다."""
    if rows is None:
        rows = []
    # [GoodCode][FUN-15] 호출마다 새 리스트를 만들어 수정함
    rows.append(item)
    return rows


def search_log_status(rows):
    """검색 목록이 있으면 완료 상태를 돌려준다."""
    status = "READY"
    if rows:
        # [GoodCode][API-23] 지역 변수에 직접 대입함
        status = "DONE"
    return status


def search_log_price(unit, count):
    """검색 단가와 수량으로 금액을 계산한다."""
    # [GoodCode][DCL-09] 계산한 값을 그대로 사용함
    price = unit * count
    return price


def search_log_titles_with_owner(rows):
    """검색 항목, 하위 항목, 그리고 항목 소유자의 제목을 모은다."""
    titles = []
    for row in rows:
        # [GoodCode][CTL-24] 안쪽 반복 변수명을 분리함
        for child in row.children:
            titles.append(child.title)
        titles.append(row.title)
    return titles


def search_log_pages():
    """검색 쪽 번호 목록을 만든다."""
    total = 5
    pages = []
    # [GoodCode][TYP-19] range() 로 반복 가능한 객체를 사용함
    for page in range(total):
        pages.append(page)
    return pages


def search_log_message(row_id, row_name):
    """검색 안내 문구를 만든다."""
    # [GoodCode][STR-21] 딕셔너리(매핑)를 전달함
    message = "검색 %(name)s (%(id)s)" % {"id": row_id, "name": row_name}
    return message


def search_log_discount(number, rate):
    """검색 할인 안내 문구를 만든다."""
    # [GoodCode][STR-22] 퍼센트 문자를 %% 로 이스케이프함
    message = "검색 번호 %d 할인율 %d%%" % (number, rate)
    return message


def search_log_summary(title, writer, count):
    """검색 요약 문구를 만든다."""
    # [GoodCode][STR-23] 값 개수를 지정자와 맞춤
    message = "제목 %s 작성자 %s 수 %d" % (title, writer, count)
    return message


def search_log_save(rows, item):
    """검색 목록에 항목을 저장한다."""
    rows.append(item)
    return item


def search_log_register(rows, item):
    """항목을 저장하고 저장 결과를 돌려준다."""
    # [GoodCode][FUN-08] 저장 함수가 저장한 값을 반환하도록 바꿈
    saved = search_log_save(rows, item)
    return saved


class SearchStore:
    """검색 저장소의 기본 틀."""

    def save(self, name):
        """이름으로 저장한다. 하위 클래스가 구현한다."""
        # [GoodCode][EXC-17] NotImplementedError 를 사용함
        raise NotImplementedError("save 를 구현해야 합니다")


class SearchMemoryStore(SearchStore):
    """메모리에 저장하는 검색 저장소."""

    def __init__(self):
        """저장된 이름 목록을 준비한다."""
        self.names = []

    def save(self, name):
        """이름을 목록에 저장한다."""
        self.names.append(name)
        return len(self.names)

class SearchRenamer:
    """검색 이름을 바꾸는 도구."""

    def __init__(self, name):
        """이름을 정한다."""
        self.name = name

    def rename(self, name):
        """새 이름으로 바꾸고 현재 이름을 돌려준다."""
        # [GoodCode][STY-06] 매개변수 값을 대입함
        self.name = name
        return self.name


UNSAFE = (search_log_has, search_log_read, search_log_pages, search_log_message, search_log_discount, search_log_summary)


def search_log_overview():
    """보조 함수들을 한 번씩 써 보고 결과를 모은다."""
    child = SimpleNamespace(title="하위", children=[])
    parent = SimpleNamespace(title="상위", children=[child])
    rows = []
    store = SearchMemoryStore()
    result = {
        "listing": search_log_listing(False),
        "handlers": len(search_log_handlers(["a", "b"])),
        "find": search_log_find(["a", "b"], "b"),
        "parse": search_log_parse(""),
        "add": len(search_log_add("a.txt", [])),
        "status": search_log_status([1]),
        "price": search_log_price(100, 2),
        "owner_titles": search_log_titles_with_owner([parent]),
        "register": search_log_register(rows, "a.txt"),
        "stored": store.save("a.txt"),
        "renamed": SearchRenamer("a").rename("b"),
    }
    return result


# [GoodCode][API-01] 직접 실행할 때만 출력함
if __name__ == "__main__":
    print("검색 모듈 단독 실행")
