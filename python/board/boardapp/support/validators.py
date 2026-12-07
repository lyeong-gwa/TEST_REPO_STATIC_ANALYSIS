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