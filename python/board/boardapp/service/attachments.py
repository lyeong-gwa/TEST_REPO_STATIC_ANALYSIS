"""첨부파일 저장, 조회, 삭제."""
import logging
from pathlib import Path

from boardapp.errors import ForbiddenError, InvalidInputError, NotFoundError, StorageError
from boardapp.models import Attachment
from boardapp.repository.attachments import AttachmentRepository
from boardapp.repository.posts import PostRepository
from boardapp.support.dates import now_text
from boardapp.support.file_names import extension, guess_content_type, is_allowed, sanitize, stored_name

logger = logging.getLogger(__name__)


def check_writer(actor, post):
    """게시글 작성자나 관리자만 첨부파일을 다룰 수 있다."""
    if post.author_id != actor.id and not actor.is_admin():
        raise ForbiddenError("작성자만 첨부파일을 관리할 수 있습니다")


class AttachmentService:
    """업로드 폴더와 attachments 테이블을 함께 관리한다."""

    def __init__(self, conn, upload_dir, max_bytes):
        """저장소, 업로드 폴더, 최대 크기를 준비한다."""
        self.attachments = AttachmentRepository(conn)
        self.posts = PostRepository(conn)
        self.upload_dir = Path(upload_dir)
        self.max_bytes = max_bytes

    def store(self, actor, post_id, upload):
        """업로드 파일을 저장하고 메타데이터를 기록한다."""
        post = self.posts.find_by_id(post_id)
        if post is None or not post.is_visible():
            raise NotFoundError("게시글을 찾을 수 없습니다", post_id)
        check_writer(actor, post)
        original = sanitize(upload.filename or "")
        if not is_allowed(original):
            raise InvalidInputError("허용되지 않는 파일 형식입니다", extension(original))
        data = upload.read()
        # [GoodCode][DOC-03] 태그를 지우고 크기 검사만 남김
        if len(data) > self.max_bytes:
            raise InvalidInputError("첨부파일 크기 제한을 넘었습니다", self.max_bytes)
        name = stored_name(original)
        try:
            self.upload_dir.joinpath(name).write_bytes(data)
        except OSError as exc:
            raise StorageError("첨부파일을 저장하지 못했습니다") from exc
        attachment = Attachment(0, post.id, original, name, len(data), guess_content_type(original), now_text())
        attachment.id = self.attachments.insert(attachment)
        return attachment

    def get(self, attachment_id):
        """첨부파일 메타데이터를 찾는다. 없으면 NotFoundError."""
        attachment = self.attachments.find_by_id(attachment_id)
        if attachment is None:
            raise NotFoundError("첨부파일을 찾을 수 없습니다", attachment_id)
        return attachment

    def path_of(self, attachment):
        """저장소 안의 실제 파일 경로를 돌려준다."""
        return self.upload_dir / attachment.stored_name

    def list_for_post(self, post_id):
        """게시글의 첨부파일 목록을 돌려준다."""
        return self.attachments.find_by_post(post_id)

    def delete(self, actor, attachment_id):
        """메타데이터를 지우고 저장된 파일도 지운다."""
        attachment = self.get(attachment_id)
        check_writer(actor, self.posts.find_by_id(attachment.post_id))
        self.attachments.delete(attachment.id)
        try:
            self.path_of(attachment).unlink()
        # [GoodCode][BLK-09][EXC-05] 이미 없는 파일임을 기록함
        except FileNotFoundError:
            logger.warning("이미 지워진 첨부파일 %s", attachment.stored_name)

    def orphan_files(self):
        """DB 에 기록되지 않은 저장 파일 이름 목록을 돌려준다."""
        known = self.attachments.all_stored_names()
        return sorted(p.name for p in self.upload_dir.iterdir() if p.is_file() and p.name not in known)
