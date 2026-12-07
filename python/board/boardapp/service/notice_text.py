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