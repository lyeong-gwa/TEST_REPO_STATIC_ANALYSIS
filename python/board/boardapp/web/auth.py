"""세션 기반 로그인 확인과 접속 위치 확인."""
from flask import current_app, request, session

from boardapp.db import get_db
from boardapp.errors import ForbiddenError, UnauthorizedError
from boardapp.service.members import MemberService
from boardapp.support.ip_matcher import IpAllowList

SESSION_KEY = "member_id"


def current_member():
    """세션에 로그인한 회원을 돌려준다. 없으면 None."""
    member = None
    member_id = session.get(SESSION_KEY)
    if member_id is not None:
        member = MemberService(get_db()).find(member_id)
    return member


def require_member():
    """로그인한 활성 회원을 돌려준다. 아니면 UnauthorizedError."""
    member = current_member()
    if member is None or not member.active:
        raise UnauthorizedError("로그인이 필요합니다")
    return member


def client_ip():
    """프록시 헤더를 고려한 접속 주소를 돌려준다."""
    address = request.remote_addr or ""
    forwarded = request.headers.get("X-Forwarded-For", "")
    if forwarded:
        address = forwarded.split(",")[0].strip()
    return address


def require_admin():
    """허용된 위치에서 접속한 관리자를 돌려준다."""
    member = require_member()
    if not member.is_admin():
        raise ForbiddenError("관리자 권한이 필요합니다")
    allow_list = IpAllowList(current_app.config["ADMIN_ALLOWED_NETWORKS"])
    if not allow_list.allows(client_ip()):
        raise ForbiddenError("허용되지 않은 위치에서 접속했습니다", client_ip())
    return member


def login(member):
    """세션에 회원을 기록한다."""
    session.clear()
    session[SESSION_KEY] = member.id


def logout():
    """세션을 비운다."""
    session.clear()
