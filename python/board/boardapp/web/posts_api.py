"""게시글 API."""
from flask import Blueprint, current_app, jsonify, request

from boardapp.db import get_db
from boardapp.service.content_policy import ContentPolicy
from boardapp.service.posts import PostService
from boardapp.support.paging import PageRequest
from boardapp.web import json_body
from boardapp.web.auth import current_member, require_member

bp = Blueprint("posts", __name__, url_prefix="/api/posts")


def post_service():
    """현재 요청용 게시글 서비스를 만든다."""
    policy = ContentPolicy(current_app.config["BLOCKED_WORDS"])
    return PostService(get_db(), policy)


@bp.get("")
def list_posts():
    """게시글 목록. category, page, size 파라미터를 받는다."""
    page = PageRequest.parse(request.args.get("page"), request.args.get("size"))
    result = post_service().list_posts(request.args.get("category"), page)
    return jsonify(result.to_dict())


@bp.post("")
def create_post():
    """게시글 등록."""
    post = post_service().create(require_member(), json_body())
    return jsonify(post.to_dict()), 201


@bp.get("/<int:post_id>")
def get_post(post_id):
    """게시글 상세. 읽을 때마다 조회수가 오른다."""
    post = post_service().view(post_id, current_member())
    return jsonify(post.to_dict())


@bp.put("/<int:post_id>")
def update_post(post_id):
    """게시글 수정."""
    post = post_service().update(require_member(), post_id, json_body())
    return jsonify(post.to_dict())


@bp.delete("/<int:post_id>")
def delete_post(post_id):
    """게시글 삭제."""
    post_service().delete(require_member(), post_id)
    return "", 204


@bp.post("/<int:post_id>/like")
def like_post(post_id):
    """좋아요."""
    added = post_service().like(require_member(), post_id)
    return jsonify({"liked": added})
