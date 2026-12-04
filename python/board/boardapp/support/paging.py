"""페이지 요청 파싱과 페이지 번호 계산."""
from dataclasses import dataclass

DEFAULT_PAGE_SIZE = 10
MAX_PAGE_SIZE = 50
WINDOW_WIDTH = 5


def _to_int(text, default):
    """정수로 바꾸고 실패하면 기본값을 쓴다."""
    try:
        value = int(text)
    except (TypeError, ValueError):
        value = default
    return value


@dataclass(frozen=True)
class PageRequest:
    """1부터 시작하는 페이지 번호와 페이지 크기."""

    page: int
    size: int

    @property
    def offset(self):
        """SQL OFFSET 값을 계산한다."""
        return (self.page - 1) * self.size

    @classmethod
    def parse(cls, page_text, size_text):
        """문자열 파라미터를 검증해 페이지 요청을 만든다. 잘못된 값은 기본값으로 바꾼다."""
        page = _to_int(page_text, 1)
        size = _to_int(size_text, DEFAULT_PAGE_SIZE)
        if page < 1:
            page = 1
        if size < 1 or size > MAX_PAGE_SIZE:
            size = DEFAULT_PAGE_SIZE
        return cls(page, size)


def page_count(total, size):
    """전체 건수와 페이지 크기로 전체 페이지 수를 계산한다."""
    # [BadCode][STY-09] 의미 없는 중첩 괄호
    pages = ((total + size - 1)) // size
    return max(pages, 1)


def page_window(current, total_pages):
    """현재 페이지를 가운데에 둔 페이지 번호 목록을 만든다."""
    # [BadCode][STY-13] 한 줄에 문장 두 개를 세미콜론으로 이어 씀
    start = max(current - WINDOW_WIDTH // 2, 1); end = min(start + WINDOW_WIDTH - 1, total_pages)
    start = max(min(start, end - WINDOW_WIDTH + 1), 1)
    return list(range(start, end + 1))


@dataclass
class PageResult:
    """한 페이지 분량의 조회 결과."""

    items: list
    total: int
    request: PageRequest

    def to_dict(self):
        """응답용 사전을 만든다. 항목은 to_dict 를 가진 객체여야 한다."""
        pages = page_count(self.total, self.request.size)
        return {
            "items": [item.to_dict() for item in self.items],
            "total": self.total,
            "page": self.request.page,
            "size": self.request.size,
            "pages": pages,
            "window": page_window(self.request.page, pages),
        }
