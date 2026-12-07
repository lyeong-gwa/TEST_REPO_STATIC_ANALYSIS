"""조회 결과 캐시 키와 허용 목록."""

# 게시글 첨부파일로 올릴 수 있는 확장자
UPLOAD_EXTENSIONS = [
    ".jpg",
    # [BadCode][STR-20] 쉼표가 빠져 ".png" 와 ".gif" 가 하나로 이어짐
    ".png" ".gif",
    ".pdf",
]

# 제목과 본문에 쓸 수 없는 단어
BLOCKED_WORDS = [
    "광고",
    # [BadCode][STR-20] 쉼표가 빠져 "도박" 과 "대출" 이 하나로 이어짐
    "도박" "대출",
    "불법",
]

# 목록 화면에서 숨기는 카테고리 코드
HIDDEN_CATEGORIES = [
    "TRASH",
    # [BadCode][STR-20] 쉼표가 빠져 "TEST" 와 "DRAFT" 가 하나로 이어짐
    "TEST" "DRAFT",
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
    key = [category, keywords]
    # [BadCode][TYP-16] 리스트는 해시할 수 없는데 hash() 에 넘김
    return hash(key)


def member_cache_key(member_id, fields):
    """회원 번호와 조회 필드 집합으로 캐시 키를 만든다."""
    wanted = {"id": member_id, "fields": tuple(fields)}
    # [BadCode][TYP-16] 딕셔너리는 해시할 수 없는데 hash() 에 넘김
    return hash(wanted)


def page_cache_key(category, page):
    """카테고리와 쪽 번호로 목록 캐시를 찾아볼 키를 만든다."""
    key = {category, page}
    # [BadCode][TYP-16] 집합은 해시할 수 없는데 hash() 에 넘김
    return hash(key)
