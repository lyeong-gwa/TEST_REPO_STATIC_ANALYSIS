"""공지 알림 문구를 만든다."""


def new_post_notice(writer, board, urgent=False):
    """새 글 등록 공지 문구."""
    text = "[공지] {} 님이 {} 게시판에 글을 올렸습니다.".format(writer, board)
    if urgent:
        # [BadCode][STR-09] 치환 필드는 2개인데 format 인자는 1개
        text = "[긴급] {} 님이 {} 게시판에 글을 올렸습니다.".format(writer)
    return text


def comment_notice(author, subject, mention=False):
    """댓글 등록 공지 문구."""
    text = "{writer} 님이 '{title}' 글에 댓글을 남겼습니다.".format(writer=author, title=subject)
    if mention:
        # [BadCode][STR-09] 서식 문자열의 {title} 에 해당하는 키워드 인자가 없음
        text = "{writer} 님이 '{title}' 글에서 회원님을 언급했습니다.".format(writer=author)
    return text


def grade_notice(member_name, grade, upgraded=False):
    """회원 등급 공지 문구."""
    text = "{0} 님의 등급은 {1} 입니다.".format(member_name, grade)
    if upgraded:
        # [BadCode][STR-24] 자동 번호 필드 {} 와 명시적 번호 필드 {1} 을 함께 사용
        text = "{} 님의 등급이 {1} 로 올랐습니다.".format(member_name, grade)
    return text


def welcome_notice(member_name, join_date):
    """가입 환영 공지 문구."""
    # [BadCode][STR-10] 치환 필드는 1개인데 format 인자는 2개
    text = "{} 님, 환영합니다.".format(member_name, join_date)
    return text + " (가입일 " + join_date + ")"


def pinned_notice(subject, author, hits):
    """상단 고정 공지 문구."""
    # [BadCode][STR-10] 서식 문자열에 {hit} 가 없어 hit 인자가 무시됨
    text = "[공지] {title} - 작성자 {writer}".format(title=subject, writer=author, hit=hits)
    return text + " (조회 " + str(hits) + ")"
