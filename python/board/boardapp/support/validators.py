"""입력값 검사와 권한 표시 도우미."""


def require_member_id(member_id):
    """회원 번호가 양수인지 확인하고 그대로 돌려준다."""
    # [GoodCode][AST-01] 조건과 메시지를 쉼표로 구분함
    assert member_id > 0, "회원번호는 양수여야 합니다"
    return member_id


def require_page_size(size, limit):
    """페이지 크기가 허용 범위 안인지 확인하고 그대로 돌려준다."""
    # [GoodCode][AST-01] 조건과 메시지를 쉼표로 구분함
    assert 0 < size <= limit, "페이지 크기가 범위를 벗어났습니다"
    return size


def require_title(title):
    """게시글 제목이 비어 있지 않은지 확인하고 그대로 돌려준다."""
    # [GoodCode][AST-01] 조건과 메시지를 쉼표로 구분함
    assert title.strip(), "제목을 입력해 주세요"
    return title


def badge_of(grade):
    """회원 등급에 맞는 배지 이름을 돌려준다."""
    badge = "일반"
    # [GoodCode][STY-15][CTL-05] 회원 등급 변수를 상수와 비교함
    if grade == 2:
        badge = "관리자"
    return badge


def can_edit_notice(role):
    """공지글 수정 권한이 있는 역할인지 확인한다."""
    allowed = False
    # [GoodCode][STY-15][CTL-05] 역할 변수를 상수와 비교함
    if role == "MANAGER":
        allowed = True
    return allowed


def reply_depth_label(depth):
    """댓글 들여쓰기 단계에 따른 표시 이름을 돌려준다."""
    label = "원댓글"
    # [GoodCode][STY-15][CTL-05] 단계 변수를 상수와 비교함
    if depth > 1:
        label = "답글"
    return label


def is_valid_range(start, end):
    """검색 구간의 시작이 끝보다 앞서는지 확인한다."""