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


# [GoodCode][OOP-39] 하위 클래스를 앞에 두어 MRO 를 일관되게 함
class PinnedBoard(NoticeItem, BoardItem):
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


# [GoodCode][OOP-39] 하위 클래스를 앞에 두어 MRO 를 일관되게 함
class ThreadView(QuoteReply, ReplyItem):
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


# [GoodCode][OOP-39] 하위 클래스를 앞에 두어 MRO 를 일관되게 함
class GalleryView(ImageFile, FileItem):
    """갤러리 화면."""

    def name(self):
        """화면 이름을 돌려준다."""
        return "gallery"


def describe():
    """세 화면의 대표 문구를 한 줄로 만든다."""
    return ", ".join([PinnedBoard().title(), ThreadView().show(), GalleryView().kind()])


if __name__ == "__main__":
    print(describe())
