"""관리자 API 테스트."""
from boardapp.service.statistics import like_rate
from tests.helpers import ADMIN, USER1, login


def test_admin_requires_role_and_location(client):
    """일반 회원과 허용되지 않은 위치의 관리자는 거부한다."""
    login(client, USER1)
    assert client.get("/api/admin/stats").status_code == 403
    login(client, ADMIN)
    assert client.get("/api/admin/stats").status_code == 200
    outside = client.get("/api/admin/stats", headers={"X-Forwarded-For": "203.0.113.7"})
    assert outside.status_code == 403


def test_stats(client):
    """대시보드 통계."""
    login(client, ADMIN)
    stats = client.get("/api/admin/stats").get_json()
    assert stats["totals"]["posts"] == 4
    assert stats["totals"]["likes"] == 3
    assert len(stats["trend"]) == 7
    assert [c["code"] for c in stats["categories"]] == ["NOTICE", "FREE", "QNA"]
    assert stats["top_authors"][0]["nickname"] == "이영희"
    assert like_rate(3, 0) == 0.0
    assert like_rate(1, 8) == 12.5


def test_hide_deactivate_and_audit(client):
    """숨김, 비활성화가 감사 로그에 남는다."""
    login(client, ADMIN)
    assert client.post("/api/admin/posts/4/hide").get_json() == {"result": "hidden"}
    deactivated = client.post("/api/admin/members/3/deactivate", json={"reason": "광고 글 반복"})
    assert deactivated.status_code == 200
    audit = client.get("/api/admin/audit").get_json()
    targets = [e["target"] for e in audit["events"]]
    assert "member:3 사유 광고 글 반복" in targets
    assert "post:4" in targets
    assert audit["summary"]["LOGIN"] == 1


def test_report_and_broadcast(client):
    """CSV 리포트와 공지 알림."""
    login(client, ADMIN)
    report = client.get("/api/admin/reports/posts.csv")
    lines = report.get_data(as_text=True).strip().split("\n")
    assert lines[0] == "id,category,title,author,views,likes,created_at"
    assert len(lines) == 5
    assert client.post("/api/admin/broadcast", json={"message": "점검 안내"}).get_json() == {"recipients": 3}
    assert client.post("/api/admin/broadcast", json={"message": " "}).status_code == 400
