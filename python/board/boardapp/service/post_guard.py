"""게시글 수정, 삭제, 이동 전에 상태를 확인하는 도우미."""


class LockedPostError(Exception):
    """잠긴 게시글을 고치려 할 때의 오류."""

    def __init__(self, message):
        """오류 설명을 기억한다."""
        self.message = message


class ClosedBoardError(Exception):
    """닫힌 게시판에 글을 쓰려 할 때의 오류."""

    def __init__(self, message):
        """오류 설명을 기억한다."""
        self.message = message


class MovedPostError(Exception):
    """이미 이동한 게시글을 다시 옮기려 할 때의 오류."""

    def __init__(self, message):
        """오류 설명을 기억한다."""
        self.message = message


def check_editable(post):
    """잠긴 글이면 LockedPostError 를 던지고, 아니면 글을 그대로 돌려준다."""
    if post["locked"]:
        # [GoodCode][EXC-16] Exception 을 상속한 클래스를 raise 함
        raise LockedPostError("잠긴 게시글은 수정할 수 없습니다")
    return post


def check_writable(board):
    """닫힌 게시판이면 ClosedBoardError 를 던지고, 아니면 게시판을 그대로 돌려준다."""
    if board["closed"]:
        # [GoodCode][EXC-16] Exception 을 상속한 클래스를 raise 함
        raise ClosedBoardError("닫힌 게시판에는 글을 쓸 수 없습니다")
    return board


def check_movable(post):
    """이미 이동한 글이면 MovedPostError 를 던지고, 아니면 글을 그대로 돌려준다."""
    if post["moved"]:
        # [GoodCode][EXC-16] Exception 을 상속한 클래스를 raise 함
        raise MovedPostError("이미 이동한 게시글입니다")
    return post
