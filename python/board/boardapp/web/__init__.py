"""REST API 블루프린트 등록과 공통 오류 처리."""
import logging

from flask import jsonify, request
from werkzeug.exceptions import HTTPException

from boardapp.errors import BoardError

logger = logging.getLogger(__name__)


def json_body():
    """요청 본문 JSON 을 사전으로 읽는다. 형식이 다르면 빈 사전."""
    body = request.get_json(silent=True)
    if not isinstance(body, dict):
        body = {}
    return body


def handle_board_error(error):
    """업무 예외를 JSON 오류 응답으로 바꾼다."""
    return jsonify(error.to_dict()), error.status_code


def handle_http_error(error):
    """Flask 기본 HTTP 오류도 같은 JSON 형식으로 돌려준다."""
    body = {"error": error.name.upper().replace(" ", "_"), "message": error.description}
    return jsonify(body), error.code


def register_error_handlers(app):
    """오류 처리기를 등록한다."""
    app.register_error_handler(BoardError, handle_board_error)
    app.register_error_handler(HTTPException, handle_http_error)


def register_blueprints(app):
    """모든 API 블루프린트를 등록한다."""
    from boardapp.web import admin_api, board_api, comments_api, members_api, posts_api

    for module in (members_api, posts_api, comments_api, board_api, admin_api):
        app.register_blueprint(module.bp)
