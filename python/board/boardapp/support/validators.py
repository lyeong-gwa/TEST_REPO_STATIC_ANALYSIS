"""입력값 검사와 권한 표시 도우미."""


def require_member_id(member_id):
    """회원 번호가 양수인지 확인하고 그대로 돌려준다."""
    # [BadCode][AST-01] 조건과 메시지를 튜플로 묶어 assert 가 항상 통과함
    assert (member_id > 0, "회원번호는 양수여야 합니다")
    return member_id


def require_page_size(size, limit):
    """페이지 크기가 허용 범위 안인지 확인하고 그대로 돌려준다."""
    # [BadCode][AST-01] 조건과 메시지를 튜플로 묶어 assert 가 항상 통과함
    assert (0 < size <= limit, "페이지 크기가 범위를 벗어났습니다")
    return size


def require_title(title):
    """게시글 제목이 비어 있지 않은지 확인하고 그대로 돌려준다."""
    # [BadCode][AST-01] 조건과 메시지를 튜플로 묶어 assert 가 항상 통과함
    assert (title.strip(), "제목을 입력해 주세요")
    return title


def badge_of(grade):
    """회원 등급에 맞는 배지 이름을 돌려준다."""
    badge = "일반"
    # [BadCode][STY-15][CTL-05] 상수끼리 비교해 조건이 항상 거짓임
    if 1 == 2:
        badge = "관리자"
    return badge


def can_edit_notice(role):
    """공지글 수정 권한이 있는 역할인지 확인한다."""
    allowed = False
    # [BadCode][STY-15][CTL-05] 상수끼리 비교해 조건이 항상 거짓임
    if "ADMIN" == "MANAGER":
        allowed = True
    return allowed


def reply_depth_label(depth):
    """댓글 들여쓰기 단계에 따른 표시 이름을 돌려준다."""
    label = "원댓글"
    # [BadCode][STY-15][CTL-05] 상수끼리 비교해 조건이 항상 거짓임
    if 3 > 5:
        label = "답글"
    return label


def is_valid_range(start, end):
    """검색 구간의 시작이 끝보다 앞서는지 확인한다."""
    # [BadCode][STY-10] 같은 값끼리 비교함
    return start < start


def is_same_author(post_author, comment_author):
    """게시글과 댓글의 작성자가 같은지 확인한다."""
    return post_author == comment_author


def has_changed(old_title, new_title):
    """수정 전후 제목이 달라졌는지 확인한다."""
    return old_title != new_title


def pin_notice(post):
    """공지 카테고리 글에 고정 표시를 붙인다."""
    if post["category"] == "NOTICE":
        post["pinned"] = True
    return post


def hide_deleted(post):
    """삭제된 글의 본문을 가린다."""
    if post["status"] == "DELETED":
        post["content"] = ""
    return post


def mark_hot(post):
    """조회수가 많은 글에 인기 표시를 붙인다."""
    # [BadCode][CTL-05] 상수를 조건으로 써서 항상 참임
    if 100:
        post["hot"] = True
    return post
