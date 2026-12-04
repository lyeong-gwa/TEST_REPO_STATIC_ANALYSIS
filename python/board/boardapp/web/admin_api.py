"""관리자 API. 관리자 권한과 허용된 접속 위치가 모두 필요하다."""
from datetime import datetime

from flask import Blueprint, Response, current_app, jsonify

from boardapp.db import get_db
from boardapp.errors import InvalidInputError
from boardapp.models import AuditEvent
from boardapp.service.audit import AuditService
from boardapp.service.content_policy import ContentPolicy
from boardapp.service.members import MemberService
from boardapp.service.notifications import NotificationService
from boardapp.service.posts import PostService
from boardapp.service.reports import ReportService
from boardapp.service.statistics import StatisticsService
from boardapp.support.dates import now_text
from boardapp.support.text import is_blank
from boardapp.web import json_body
from boardapp.web.auth import client_ip, require_admin

bp = Blueprint("admin", __name__, url_prefix="/api/admin")
# [BadCode][DOC-03] 수정 필요 태그가 운영 소스에 남아 있음
AUDIT_PAGE_LIMIT = 50  # FIXME 감사 로그 화면에 페이지 이동이 없음


@bp.get("/stats")
def stats():
    """대시보드 통계."""
    require_admin()
    return jsonify(StatisticsService(get_db()).snapshot(datetime.now()))


@bp.get("/audit")
def audit():
    """최근 감사 로그와 동작별 건수."""
    require_admin()
    service = AuditService(get_db())
    events = [e.to_dict() for e in service.recent(AUDIT_PAGE_LIMIT)]
    return jsonify({"events": events, "summary": service.summary()})


@bp.post("/posts/<int:post_id>/hide")
def hide_post(post_id):
    """게시글 숨김."""
    admin = require_admin()
    PostService(get_db(), ContentPolicy(current_app.config["BLOCKED_WORDS"])).hide(post_id)
    AuditService(get_db()).record(AuditEvent(admin.id, "POST_HIDE", f"post:{post_id}", client_ip()))
    return jsonify({"result": "hidden"})


@bp.post("/members/<int:member_id>/deactivate")
def deactivate_member(member_id):
    """회원 비활성화. reason 을 감사 로그에 남긴다."""
    admin = require_admin()
    member = MemberService(get_db()).deactivate(member_id)
    reason = str(json_body().get("reason", ""))
    AuditService(get_db()).record_event(
        admin.id, "MEMBER_DEACTIVATE", f"member:{member.id}", client_ip(), now_text(), reason
    )
    return jsonify(member.to_public())


@bp.post("/broadcast")
def broadcast():
    """활성 회원 전체에게 공지 알림을 보낸다."""
    require_admin()
    message = str(json_body().get("message", ""))
    if is_blank(message):
        raise InvalidInputError("공지 내용을 입력해 주세요")
    recipients = MemberService(get_db()).active_member_ids()
    NotificationService.shared().broadcast(recipients, message)
    return jsonify({"recipients": len(recipients)})


@bp.get("/reports/posts.csv")
def posts_report():
    """공개 게시글 현황 CSV."""
    require_admin()
    body = ReportService(get_db()).posts_csv()
    download_headers = {"Content-Disposition": "attachment; filename=posts.csv"}
    return Response(body, mimetype="text/csv", headers=download_headers)
