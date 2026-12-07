"""공지 알림 문구를 만든다."""


def new_post_notice(writer, board, urgent=False):
    """새 글 등록 공지 문구."""
    text = "[공지] {} 님이 {} 게시판에 글을 올렸습니다.".format(writer, board)
    if urgent:
        # [GoodCode][STR-09] 필드 수만큼 인자 전달
        text = "[긴급] {} 님이 {} 게시판에 글을 올렸습니다.".format(writer, board)
    return text


def comment_notice(author, subject, mention=False):
    """댓글 등록 공지 문구."""
    text = "{writer} 님이 '{title}' 글에 댓글을 남겼습니다.".format(writer=author, title=subject)
    if mention:
        # [GoodCode][STR-09] title 키워드 인자 추가
        text = "{writer} 님이 '{title}' 글에서 회원님을 언급했습니다.".format(writer=author, title=subject)
    return text


def grade_notice(member_name, grade, upgraded=False):
    """회원 등급 공지 문구."""
    text = "{0} 님의 등급은 {1} 입니다.".format(member_name, grade)
    if upgraded:
        # [GoodCode][STR-24] 명시적 번호 필드로 통일
        text = "{0} 님의 등급이 {1} 로 올랐습니다.".format(member_name, grade)
    return text


def welcome_notice(member_name, join_date):
    """가입 환영 공지 문구."""
    # [GoodCode][STR-10] 사용하지 않는 인자를 제거
    text = "{} 님, 환영합니다.".format(member_name)
    return text + " (가입일 " + join_date + ")"


def pinned_notice(subject, author, hits):
    """상단 고정 공지 문구."""
    # [GoodCode][STR-10] 사용하지 않는 키워드 인자를 제거
    text = "[공지] {title} - 작성자 {writer}".format(title=subject, writer=author)
    return text + " (조회 " + str(hits) + ")"
