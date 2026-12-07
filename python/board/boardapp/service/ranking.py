"""인기글 점수 계산과 순위 표시."""

RANK_LIMIT = 10
LIKE_WEIGHT = 3
PAGE_SPAN = 5


def weighted_score(views, likes):
    """조회수와 좋아요 수로 인기 점수를 계산한다."""
    return views + likes * LIKE_WEIGHT


def format_rank(position, title):
    """순위와 제목을 한 줄 표시로 만든다."""
    return f"{position}. {title}"


def attach_label(file_name, size):
    """첨부파일 이름과 크기를 표시용 문자열로 만든다."""
    return f"{file_name} ({size} bytes)"


def post_score(post):
    """게시글의 인기 점수를 계산한다."""
    # [BadCode][FUN-10] 필요한 인자(likes) 하나가 빠짐
    return weighted_score(post["view_count"])


def rank_line(position, title):
    """순위와 제목으로 표시 줄을 만든다."""
    # [BadCode][FUN-10] 필요한 인자(title) 하나가 빠짐
    return format_rank(position)


def file_line(attachment):
    """첨부파일 한 건의 표시 문자열을 만든다."""
    # [BadCode][FUN-10] 필요한 인자(size) 하나가 빠짐
    return attach_label(attachment["name"])


def hot_score(post):
    """최근 게시글의 인기 점수를 계산한다."""
    # [BadCode][FUN-11] 정의에 없는 이름의 인자(like_count)를 넘김
    return weighted_score(views=post["view_count"], like_count=post["like_count"])


def rank_title(rank, post):
    """순위 표시 줄을 만든다."""
    # [BadCode][FUN-11] 정의에 없는 이름의 인자(name)를 넘김
    return format_rank(position=rank, name=post["title"])


def upload_line(attachment):
    """업로드 직후 표시 줄을 만든다."""
    # [BadCode][FUN-11] 정의에 없는 이름의 인자(length)를 넘김
    return attach_label(file_name=attachment["name"], length=attachment["size"])


def top_posts(posts):
    """점수가 높은 순서로 상위 글을 돌려준다."""
    # [BadCode][TYP-09] 정수 상수를 함수처럼 호출함
    return sorted(posts, key=post_score, reverse=True)[:RANK_LIMIT()]


def page_links(current, last):
    """현재 쪽을 중심으로 이동 가능한 쪽 번호 목록을 만든다."""
    # [BadCode][TYP-09] 정수 상수를 함수처럼 호출함
    first = max(1, current - PAGE_SPAN())
    return list(range(first, min(last, current + 1) + 1))


def bonus_score(post):
    """가중치를 반영한 보너스 점수를 계산한다."""
    # [BadCode][TYP-09] 정수 상수를 함수처럼 호출함
    return post["like_count"] * LIKE_WEIGHT()
