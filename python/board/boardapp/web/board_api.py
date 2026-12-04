"""카테고리, 검색, 첨부파일 API."""
from flask import Blueprint, current_app, jsonify, request, send_file

from boardapp.db import get_db
from boardapp.errors import InvalidInputError
from boardapp.repository.categories import CategoryRepository
from boardapp.service.attachments import AttachmentService
from boardapp.service.search import SearchService
from boardapp.web.auth import require_member

bp = Blueprint("board", __name__, url_prefix="/api")


def attachment_service():
    """현재 요청용 첨부파일 서비스를 만든다."""
    config = current_app.config
    return AttachmentService(get_db(), config["UPLOAD_DIR"], config["MAX_ATTACHMENT_BYTES"])


@bp.get("/categories")
def categories():
    """카테고리 목록."""
    return jsonify([c.to_dict() for c in CategoryRepository(get_db()).find_all()])


@bp.get("/search")
def search():
    """제목과 내용 검색. q 파라미터를 받는다."""
    keyword = request.args.get("q", "")
    # [BadCode][STY-06] 변수를 자기 자신에게 다시 할당함
    keyword = keyword
    hits = SearchService(get_db(), current_app.config["SEARCH_LIMIT"]).search(keyword)
    return jsonify({"query": keyword, "hits": hits})


@bp.post("/posts/<int:post_id>/attachments")
def upload_attachment(post_id):
    """multipart 의 file 필드로 첨부파일을 올린다."""
    upload = request.files.get("file")
    if upload is None:
        raise InvalidInputError("file 필드가 필요합니다")
    attachment = attachment_service().store(require_member(), post_id, upload)
    return jsonify(attachment.to_dict()), 201


@bp.get("/posts/<int:post_id>/attachments")
def list_attachments(post_id):
    """게시글의 첨부파일 목록."""
    return jsonify([a.to_dict() for a in attachment_service().list_for_post(post_id)])


@bp.get("/attachments/<int:attachment_id>")
def download_attachment(attachment_id):
    """첨부파일 내려받기."""
    service = attachment_service()
    attachment = service.get(attachment_id)
    return send_file(
        service.path_of(attachment),
        mimetype=attachment.content_type,
        as_attachment=True,
        download_name=attachment.original_name,
    )


@bp.delete("/attachments/<int:attachment_id>")
def delete_attachment(attachment_id):
    """첨부파일 삭제."""
    attachment_service().delete(require_member(), attachment_id)
    return "", 204
