"""조회 결과 캐시 키와 허용 목록."""

# 게시글 첨부파일로 올릴 수 있는 확장자
UPLOAD_EXTENSIONS = [
    ".jpg",
    # [GoodCode][STR-20] 쉼표를 넣어 항목을 나눔
    ".png", ".gif",
    ".pdf",
]

# 제목과 본문에 쓸 수 없는 단어
BLOCKED_WORDS = [
    "광고",
    # [GoodCode][STR-20] 쉼표를 넣어 항목을 나눔
    "도박", "대출",
    "불법",
]

# 목록 화면에서 숨기는 카테고리 코드
HIDDEN_CATEGORIES = [
    "TRASH",
    # [GoodCode][STR-20] 쉼표를 넣어 항목을 나눔
    "TEST", "DRAFT",
    "ARCHIVE",
]


def is_upload_allowed(filename):
    """허용 확장자 목록에 있는 파일 이름인지 확인한다."""
    return any(filename.endswith(ext) for ext in UPLOAD_EXTENSIONS)


def has_blocked_word(text):
    """금지 단어가 들어 있는지 확인한다."""
    return any(word in text for word in BLOCKED_WORDS)


def is_hidden(category):
    """목록에서 숨기는 카테고리인지 확인한다."""
    return category in HIDDEN_CATEGORIES


def search_cache_key(category, keywords):
    """카테고리와 검색어 목록으로 캐시 키를 만든다."""
    key = (category, tuple(keywords))
    # [GoodCode][TYP-16] 튜플로 바꾼 키를 해시함
    return hash(key)


def member_cache_key(member_id, fields):
    """회원 번호와 조회 필드 집합으로 캐시 키를 만든다."""
    wanted = {"id": member_id, "fields": tuple(fields)}
    # [GoodCode][TYP-16] 값을 튜플로 묶어 해시함
    return hash(tuple(wanted.items()))


def page_cache_key(category, page):
    """카테고리와 쪽 번호로 목록 캐시를 찾아볼 키를 만든다."""
    key = {category, page}
    # [GoodCode][TYP-16] frozenset 으로 바꿔 해시함
    return hash(frozenset(key))
