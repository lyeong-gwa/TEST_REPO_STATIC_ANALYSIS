"""댓글 API."""
from flask import Blueprint, jsonify

from boardapp.db import get_db
from boardapp.service.comments import CommentService
from boardapp.service.notifications import NotificationService
from boardapp.web import json_body
from boardapp.web.auth import require_member

bp = Blueprint("comments", __name__, url_prefix="/api")


def comment_service():
    """현재 요청용 댓글 서비스를 만든다."""
    return CommentService(get_db(), NotificationService.shared())


@bp.get("/posts/<int:post_id>/comments")
def list_comments(post_id):
    """게시글의 댓글 트리."""
    roots = comment_service().list_for_post(post_id)
    return jsonify([c.to_dict() for c in roots])


@bp.post("/posts/<int:post_id>/comments")
def add_comment(post_id):
    """댓글이나 답글 등록."""
    body = json_body()
    # [GoodCode][STY-13] if 문의 본문을 다음 줄로 나눔
    if "content" in body:
        body["content"] = str(body["content"])
    comment = comment_service().add(require_member(), post_id, body)
    return jsonify(comment.to_dict()), 201


@bp.delete("/comments/<int:comment_id>")
def delete_comment(comment_id):
    """댓글 삭제."""
    comment_service().delete(require_member(), comment_id)
    return "", 204
