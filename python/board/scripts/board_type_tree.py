"""게시판 종류, 답글, 파일 목록 화면의 클래스 계층을 출력하는 운영 스크립트."""


class BoardItem(object):
    """게시판 항목."""

    def title(self):
        """항목 제목을 돌려준다."""
        return "post"


class NoticeItem(BoardItem):
    """공지 항목."""

    def title(self):
        """항목 제목을 돌려준다."""
        return "notice"


# [BadCode][OOP-39] 상위 클래스(BoardItem)가 하위 클래스(NoticeItem)보다 앞에 와서 MRO 가 일관되지 않음
class PinnedBoard(BoardItem, NoticeItem):
    """고정 공지 게시판."""

    def name(self):
        """화면 이름을 돌려준다."""
        return "pinned"


class ReplyItem(object):
    """답글 항목."""

    def show(self):
        """답글 표시 문구를 돌려준다."""
        return "reply"


class QuoteReply(ReplyItem):
    """인용 답글 항목."""

    def show(self):
        """답글 표시 문구를 돌려준다."""
        return "quote"


# [BadCode][OOP-39] 상위 클래스(ReplyItem)가 하위 클래스(QuoteReply)보다 앞에 와서 MRO 가 일관되지 않음
class ThreadView(ReplyItem, QuoteReply):
    """답글 묶음 화면."""

    def name(self):
        """화면 이름을 돌려준다."""
        return "thread"


class FileItem(object):
    """첨부파일 항목."""

    def kind(self):
        """파일 종류를 돌려준다."""
        return "file"


class ImageFile(FileItem):
    """이미지 첨부파일 항목."""

    def kind(self):
        """파일 종류를 돌려준다."""
        return "image"


# [BadCode][OOP-39] 상위 클래스(FileItem)가 하위 클래스(ImageFile)보다 앞에 와서 MRO 가 일관되지 않음
class GalleryView(FileItem, ImageFile):
    """갤러리 화면."""

    def name(self):
        """화면 이름을 돌려준다."""
        return "gallery"


def describe():
    """세 화면의 대표 문구를 한 줄로 만든다."""
    return ", ".join([PinnedBoard().title(), ThreadView().show(), GalleryView().kind()])


if __name__ == "__main__":
    print(describe())
