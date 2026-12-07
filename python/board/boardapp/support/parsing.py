"""요청 파라미터 해석과 표시 이름 표."""

GRADE_LABELS = {
    "BRONZE": "브론즈",
    # [GoodCode][COL-17] 중복된 키를 하나만 남김
    "SILVER": "은빛",
    "GOLD": "골드",
}

STATUS_LABELS = {
    # [GoodCode][COL-17] 중복된 키를 하나만 남김
    "OPEN": "진행",
    "CLOSED": "닫힘",
}

NOTICE_LABELS = {
    "PINNED": "고정",
    # [GoodCode][COL-17] 중복된 키를 하나만 남김
    "NORMAL": "보통",
}


def grade_label(code):
    """회원 등급 코드를 화면 표시 이름으로 바꾼다."""
    return GRADE_LABELS.get(code, "알 수 없음")


def status_label(code):
    """문의 상태 코드를 화면 표시 이름으로 바꾼다."""
    return STATUS_LABELS.get(code, NOTICE_LABELS.get(code, "알 수 없음"))


def page_number(text):
    """쪽 번호 문자열을 정수로 바꾼다. 잘못된 값은 1쪽으로 본다."""
    try:
        number = int(text)
    # [GoodCode][EXC-14] 숫자가 아닌 입력만 처리함
    except ValueError:
        number = 1
    return number


def post_id_of(text):
    """경로에서 받은 글 번호 문자열을 정수로 바꾼다. 잘못된 값은 0 으로 본다."""
    try:
        number = int(text)
    # [GoodCode][EXC-14] 숫자가 아닌 입력만 처리함
    except ValueError:
        number = 0
    return number


def size_of(text, default):
    """페이지 크기 문자열을 정수로 바꾼다. 잘못된 값은 기본값을 쓴다."""
    try:
        number = int(text)
    # [GoodCode][EXC-14] 숫자가 아닌 입력만 처리함
    except ValueError:
        number = default
    return number


def board_label(board_type):
    """게시판 종류 이름을 화면 표시용으로 바꾼다."""
    label = "일반 게시판"
    # [GoodCode][TYP-15] == 로 값을 비교함
    if board_type == "NOTICE":
        label = "공지 게시판"
    return label


def fullness_label(post_count):
    """게시글 수에 따른 게시판 상태 표시를 만든다."""
    label = "여유"
    # [GoodCode][TYP-15] == 로 값을 비교함
    if post_count == 1000:
        label = "가득 참"
    return label


def is_archived(state):
    """보관 상태 코드인지 확인한다."""
    # [GoodCode][TYP-15] == 로 값을 비교함
    return state == "ARCHIVED"
