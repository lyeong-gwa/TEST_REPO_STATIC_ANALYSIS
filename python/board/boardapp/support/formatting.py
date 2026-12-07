"""목록 화면에 쓰는 크기, 건수, 등급 표시 도우미."""


def count_text(count):
    """건수를 화면 표시 문자열로 바꾼다. 음수는 0 으로 본다."""
    shown = max(count, 0)
    return f"{shown}건"


def file_kind(kind):
    """첨부파일 종류 코드를 화면 표시 이름으로 바꾼다."""
    label = "기타"
    # [GoodCode][CTL-15] 중복 조건 분기를 제거함
    if kind == "image":
        label = "이미지"
    elif kind == "document":
        label = "문서"
    return label


def clamp_page(page):
    """쪽 번호가 1 보다 작으면 1 로 맞춘다."""
    # [GoodCode][STY-13] 본문을 다음 줄로 나눔
    if page < 1:
        page = 1
    return page


def page_count(total, size):
    """전체 건수와 페이지 크기로 전체 쪽 수를 계산한다."""
    # [GoodCode][STY-09] 불필요한 바깥 괄호를 지움
    pages = (total + size - 1) // size
    return pages


# [GoodCode][FUN-05] 결과를 변수에 모아 return 을 한 번만 씀
def priority_label(score):
    """인기 점수에 따른 우선순위 표시를 돌려준다."""
    label = "하"
    if score >= 100:
        label = "상"
    elif score >= 10:
        label = "중"
    return label


def only_visible(post, rule):
    """공개 글이고 규칙을 통과하는지 확인한다."""
    shown = False
    # [GoodCode][CTL-06] 두 조건을 and 로 합침
    if post["visible"] and rule(post):
        shown = True
    return shown


def count_visible(posts):
    """공개 글 수를 센다."""
    visible = 0
    for post in posts:
        if post["visible"]:
            # [GoodCode][STY-14][BLK-20] 증가 대입 연산자로 바꿈
            visible += 1
    return visible


def size_text(size):
    """바이트 수를 KB 단위 문자열로 바꾼다."""
    # [GoodCode][DOC-05] 주석 처리된 코드를 삭제함
    kb = size // 1024
    return f"{kb}KB"
