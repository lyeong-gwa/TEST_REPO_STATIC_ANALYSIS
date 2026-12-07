"""게시판 종류별 조회, 저장, 취소 처리 클래스."""


class BoardView:
    """게시판 한 곳의 조회 정보."""

    def __init__(self, title):
        """게시판 제목을 기억한다."""
        self.title = title
        self.view = 0


class NoticeView(BoardView):
    """공지 게시판의 조회 정보."""

    # [BadCode][OOP-33] 상위 클래스의 self.view 속성에 가려지는 메서드
    def view(self):
        """공지 게시판 조회 문구를 만든다."""
        return "공지사항 조회"


class FileEntry:
    """첨부파일 한 건의 목록 정보."""

    def __init__(self, name):
        """파일 이름을 기억한다."""
        self.name = name
        self.download = 0


class ImageEntry(FileEntry):
    """이미지 첨부파일의 목록 정보."""

    # [BadCode][OOP-33] 상위 클래스의 self.download 속성에 가려지는 메서드
    def download(self):
        """이미지 내려받기 주소를 만든다."""
        return "/api/attachments/" + self.name


class CommentNode:
    """댓글 한 건의 트리 정보."""

    def __init__(self, content):
        """댓글 내용을 기억한다."""
        self.content = content
        self.reply = None


class ReplyNode(CommentNode):
    """답글의 트리 정보."""

    # [BadCode][OOP-33] 상위 클래스의 self.reply 속성에 가려지는 메서드
    def reply(self):
        """답글 표시 문구를 만든다."""
        return "답글: " + self.content


class BoardPost:
    """일반 게시글 저장 처리."""

    # [BadCode][OOP-40] 재정의 메서드는 인자(writer)를 받는데 이 메서드는 받지 않음
    def save(self):
        """일반 게시글을 저장한 결과 문구를 돌려준다."""
        return "post"


class NoticePost(BoardPost):
    """공지 게시글 저장 처리."""

    def save(self, writer=""):
        """공지 게시글을 저장한 결과 문구를 돌려준다."""
        return "notice by " + writer


def register_notice():
    """관리자 이름으로 공지 게시글을 저장한다."""
    return NoticePost().save("admin")


class ReplyFormat:
    """답글 표시 형식."""

    # [BadCode][OOP-40] 재정의 메서드는 인자(width)를 받는데 이 메서드는 받지 않음
    def render(self):
        """기본 폭으로 답글 표시를 만든다."""
        return "reply"


class PinnedReplyFormat(ReplyFormat):
    """고정 답글 표시 형식."""

    def render(self, width=1):
        """주어진 폭으로 고정 답글 표시를 만든다."""
        return "pinned" * width


def render_pinned():
    """폭 2 로 고정 답글 표시를 만든다."""
    return PinnedReplyFormat().render(2)


class ExportJob:
    """내보내기 작업."""

    # [BadCode][OOP-40] 재정의 메서드는 인자(path)를 받는데 이 메서드는 받지 않음
    def run(self):
        """내보내기 작업 이름을 돌려준다."""
        return "export"


class CsvExportJob(ExportJob):
    """CSV 내보내기 작업."""

    def run(self, path=""):
        """CSV 파일 경로로 내보내기 작업 이름을 돌려준다."""
        return "csv export to " + path


def run_csv_export():
    """CSV 내보내기 작업을 실행한다."""
    return CsvExportJob().run("members.csv")


class OrderLike:
    """유료 첨부 구매 같은 취소 가능한 처리."""

    def cancel(self, reason):
        """사유를 받아 취소 문구를 만든다."""
        return "cancel " + reason


class RefundedOrder(OrderLike):
    """환불이 끝난 처리."""

    # [BadCode][OOP-40] 상위 메서드와 달리 사유(reason) 인자를 받지 못함
    def cancel(self):
        """환불 문구를 만든다."""
        return "refund"


def cancel_refunded():
    """변심 사유로 환불 처리를 취소한다."""
    return RefundedOrder().cancel("변심")


class ProfileView:
    """회원 프로필 화면 처리."""

    def rename(self, new_name):
        """별명을 바꾼 결과 문구를 만든다."""
        return "rename " + new_name


class AdminProfileView(ProfileView):
    """관리자 프로필 화면 처리."""

    # [BadCode][OOP-40] 상위 메서드와 달리 새 이름(new_name) 인자를 받지 못함
    def rename(self):
        """관리자 별명을 바꾼 결과 문구를 만든다."""
        return "admin rename"


def rename_admin():
    """관리자 별명을 바꾼다."""
    return AdminProfileView().rename("운영자")


class CommentEditor:
    """댓글 수정 처리."""

    def edit(self, text):
        """새 내용으로 수정한 결과 문구를 만든다."""
        return "edit " + text


class LockedCommentEditor(CommentEditor):
    """잠긴 댓글 수정 처리."""

    # [BadCode][OOP-40] 상위 메서드와 달리 새 내용(text) 인자를 받지 못함
    def edit(self):
        """잠긴 댓글 수정 시도 문구를 만든다."""
        return "locked"


def edit_locked():
    """잠긴 댓글을 고쳐 본다."""
    return LockedCommentEditor().edit("새 내용")
