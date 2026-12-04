"""회원 API."""
from flask import Blueprint, jsonify

from boardapp.db import get_db
from boardapp.models import AuditEvent
from boardapp.service.audit import AuditService
from boardapp.service.members import MemberService
from boardapp.web import json_body
from boardapp.web.auth import client_ip, login, logout, require_member

bp = Blueprint("members", __name__, url_prefix="/api/members")


@bp.post("")
def join():
    """회원 가입."""
    member = MemberService(get_db()).join(json_body())
    return jsonify(member.to_public()), 201


@bp.post("/login")
def login_member():
    """로그인하고 세션을 만든다."""
    body = json_body()
    member = MemberService(get_db()).authenticate(str(body.get("login_id", "")), str(body.get("password", "")))
    login(member)
    AuditService(get_db()).record(AuditEvent(member.id, "LOGIN", member.login_id, client_ip()))
    return jsonify(member.to_public())


@bp.post("/logout")
def logout_member():
    """로그아웃한다."""
    logout()
    return jsonify({"result": "ok"})


@bp.get("/me")
def me():
    """로그인한 회원 정보를 돌려준다."""
    member = require_member()
    body = member.to_public()
    body["email"] = member.email
    return jsonify(body)


@bp.put("/me")
def update_me():
    """로그인한 회원의 별명과 이메일을 바꾼다."""
    member = MemberService(get_db()).update_profile(require_member().id, json_body())
    return jsonify(member.to_public())
