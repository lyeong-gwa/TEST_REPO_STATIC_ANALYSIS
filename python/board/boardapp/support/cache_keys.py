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