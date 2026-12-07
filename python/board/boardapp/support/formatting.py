"""목록 화면에 쓰는 크기, 건수, 등급 표시 도우미."""


def count_text(count):
    """건수를 화면 표시 문자열로 바꾼다. 음수는 0 으로 본다."""
    shown = max(count, 0)
    return f"{shown}건"


def file_kind(kind):
    """첨부파일 종류 코드를 화면 표시 이름으로 바꾼다."""
    label = "기타"
    # [BadCode][CTL-15] if 와 elif 의 조건이 같아 두 번째 분기는 실행되지 않음
    if kind == "image":
        label = "이미지"
    elif kind == "image":
        label = "사진"
    elif kind == "document":
        label = "문서"
    return label


def clamp_page(page):
    """쪽 번호가 1 보다 작으면 1 로 맞춘다."""
    # [BadCode][STY-13] if 문과 본문을 한 줄에 씀
    if page < 1: page = 1
    return page


def page_count(total, size):
    """전체 건수와 페이지 크기로 전체 쪽 수를 계산한다."""
    # [BadCode][STY-09] 의미 없는 중첩 괄호
    pages = ((total + size - 1) // size)
    return pages


# [BadCode][FUN-05] return 문이 너무 많은 함수
def priority_label(score):
    """인기 점수에 따른 우선순위 표시를 돌려준다."""
    if score >= 100:
        return "상"
    if score >= 10:
        return "중"
    return "하"


def only_visible(post, rule):
    """공개 글이고 규칙을 통과하는지 확인한다."""
    shown = False
    # [BadCode][CTL-06] 합칠 수 있는 if 문을 중첩함
    if post["visible"]:
        if rule(post):
            shown = True
    return shown


def count_visible(posts):
    """공개 글 수를 센다."""
    visible = 0
    for post in posts:
        if post["visible"]:
            # [BadCode][STY-14][BLK-20] 파이썬에 없는 증가 연산자를 씀 (값이 바뀌지 않음)
            ++visible
    return visible


def size_text(size):
    """바이트 수를 KB 단위 문자열로 바꾼다."""
    # [BadCode][DOC-05] 사용하지 않는 코드가 주석으로 남아 있음
    # if size > 1048576:
    #     kb = size / 1024
    #     kb = kb / 1024
    kb = size // 1024
    return f"{kb}KB"
