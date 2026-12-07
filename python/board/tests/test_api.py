"""REST API 통합 테스트."""
import io

from tests.helpers import USER1, USER2, login


def test_join_login_and_me(client):
    """가입, 로그인, 내 정보, 로그아웃."""
    joined = client.post("/api/members", json={
        "login_id": "apiuser", "nickname": "API", "email": "api@example.com", "password": "password1!",
    })
    assert joined.status_code == 201
    login(client, ["apiuser", "password1!"])
    me = client.get("/api/members/me").get_json()
    assert me["email"] == "api@example.com"
    assert client.put("/api/members/me", json={"nickname": "에이피아이"}).get_json()["nickname"] == "에이피아이"
    client.post("/api/members/logout")
    assert client.get("/api/members/me").status_code == 401


def test_post_lifecycle(client):
    """글 등록, 목록, 상세, 수정, 좋아요, 삭제."""
    assert client.post("/api/posts", json={"title": "t", "content": "c"}).status_code == 401
    login(client, USER1)
    created = client.post("/api/posts", json={"category": "FREE", "title": "새 글", "content": "내용"})
    assert created.status_code == 201
    post_id = created.get_json()["id"]
    listing = client.get("/api/posts?category=FREE&page=1&size=2").get_json()
    assert listing["total"] == 3
    assert listing["pages"] == 2
    assert client.get(f"/api/posts/{post_id}").get_json()["view_count"] == 1
    assert client.put(f"/api/posts/{post_id}", json={"title": "고친 글"}).get_json()["title"] == "고친 글"
    assert client.post("/api/posts/3/like").get_json() == {"liked": True}
    # [GoodCode][AST-03] 요청 결과를 먼저 변수에 받고 그 값을 검사함
    removed = client.delete(f"/api/posts/{post_id}")
    assert removed.status_code == 204
    assert client.get(f"/api/posts/{post_id}").status_code == 404


def test_comments_api(client):
    """댓글 등록, 조회, 삭제 권한."""
    login(client, USER1)
    added = client.post("/api/posts/3/comments", json={"content": 123})
    assert added.status_code == 201
    comment_id = added.get_json()["id"]
    tree = client.get("/api/posts/3/comments").get_json()
    assert [c["content"] for c in tree][-1] == "123"
    login(client, USER2)
    # [GoodCode][AST-03] 요청 결과를 먼저 변수에 받고 그 값을 검사함
    refused = client.delete(f"/api/comments/{comment_id}")
    assert refused.status_code == 403


def test_search_and_categories(client):
    """카테고리 목록과 검색 결과 강조 표시."""
    codes = [c["code"] for c in client.get("/api/categories").get_json()]
    assert codes == ["NOTICE", "FREE", "QNA", "ARCHIVE"]
    body = client.get("/api/search", query_string={"q": "sqlite, flask"}).get_json()
    assert body["hits"][0]["id"] == 3
    assert "<mark>sqlite</mark>" in body["hits"][0]["title"]
    assert client.get("/api/search?q=").status_code == 400


def test_attachment_upload_download(client):
    """첨부파일 업로드, 목록, 내려받기, 삭제."""
    login(client, USER2)
    form = {"file": (io.BytesIO(b"lunch menu"), "menu.txt")}
    uploaded = client.post("/api/posts/4/attachments", data=form, content_type="multipart/form-data")
    assert uploaded.status_code == 201
    attachment_id = uploaded.get_json()["id"]
    assert len(client.get("/api/posts/4/attachments").get_json()) == 1
    download = client.get(f"/api/attachments/{attachment_id}")
    assert download.data == b"lunch menu"
    download.close()
    assert client.post("/api/posts/4/attachments", data={}).status_code == 400
    deleted = client.delete(f"/api/attachments/{attachment_id}")
    assert deleted.status_code == 204


def test_errors_are_json(client):
    """없는 경로와 없는 글은 JSON 오류로 응답한다."""
    missing = client.get("/api/nowhere")
    assert missing.status_code == 404
    assert missing.get_json()["error"] == "NOT_FOUND"
    assert client.get("/api/posts/999").get_json()["error"] == "NOT_FOUND"
