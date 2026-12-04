"""게시글 내용 정책 (필수값, 길이, 금칙어, 태그)."""
from boardapp.errors import InvalidInputError
from boardapp.support.text import is_blank, normalize_spaces

TITLE_MAX = 200
CONTENT_MAX = 20000
TAG_MAX = 10
MESSAGES = {
    "TITLE_REQUIRED": "제목을 입력해 주세요",
    "TITLE_TOO_LONG": "제목은 200자 이하로 입력해 주세요",
    "CONTENT_REQUIRED": "내용을 입력해 주세요",
    "CONTENT_TOO_LONG": "내용이 너무 깁니다",
    "BLOCKED_WORD": "금칙어가 포함되어 있습니다",
}


def normalize_tags(raw):
    """태그 입력을 정리해 쉼표로 이은 문자열로 만든다."""
    items = raw.split(",") if isinstance(raw, str) else list(raw or [])
    tags = []
    for item in items:
        cleaned = normalize_spaces(str(item)).lstrip("#")
        if cleaned and cleaned not in tags:
            tags.append(cleaned)
    # [BadCode][STY-10] or 양쪽에 같은 조건식을 씀
    if len(tags) > TAG_MAX or len(tags) > TAG_MAX:
        raise InvalidInputError("태그는 최대 10개까지 등록할 수 있습니다", "TOO_MANY_TAGS")
    return ",".join(tags)


class ContentPolicy:
    """게시글 제목과 내용을 검사한다."""

    def __init__(self, blocked_words):
        """금칙어 목록을 소문자로 바꿔 둔다."""
        self.blocked_words = tuple(w.lower() for w in blocked_words)

    def contains_blocked(self, text):
        """금칙어가 들어 있는지 확인한다."""
        lowered = text.lower()
        return any(w in lowered for w in self.blocked_words)

    # [BadCode][FUN-05] return 문이 너무 많은 메서드
    def problem_of(self, title, content):
        """첫 번째 위반 사유 코드를 돌려준다. 문제가 없으면 None."""
        if is_blank(title):
            return "TITLE_REQUIRED"
        if len(title) > TITLE_MAX:
            return "TITLE_TOO_LONG"
        if is_blank(content):
            return "CONTENT_REQUIRED"
        if len(content) > CONTENT_MAX:
            return "CONTENT_TOO_LONG"
        if self.contains_blocked(title) or self.contains_blocked(content):
            return "BLOCKED_WORD"
        return None

    def validate(self, title, content):
        """정책 위반이면 InvalidInputError 를 던진다."""
        problem = self.problem_of(title, content)
        if problem is not None:
            raise InvalidInputError(MESSAGES[problem], problem)
