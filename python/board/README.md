# 게시판 서비스 (Python)

Flask 3 + sqlite3 로 만든 게시판 REST API 이다. Java 판(`../../java/board`)과 같은 도메인
(회원, 게시글, 댓글, 카테고리, 첨부파일, 검색, 알림, 감사 로그, 통계, 관리자)을 다룬다.

## 실행

```
pip install -r requirements.txt
python wsgi.py              # http://127.0.0.1:5000
pytest                      # 테스트
```

환경 변수: `BOARD_DATABASE`(sqlite 파일), `BOARD_UPLOAD_DIR`(첨부 저장 폴더), `BOARD_INIT_DB`(1 이면 기동 시
schema.sql/data.sql 로 초기화), `BOARD_SECRET_KEY`.

## 구조

| 경로 | 내용 |
|---|---|
| boardapp/__init__.py | 애플리케이션 팩토리 `create_app` |
| boardapp/config.py, db.py, errors.py, models.py | 설정, SQLite 연결, 예외, 도메인 모델 |
| boardapp/repository/ | 테이블별 SQL 접근 (+ 통계 DAO) |
| boardapp/service/ | 업무 로직 (회원, 게시글, 댓글, 첨부, 검색, 알림, 감사, 통계, 리포트, 내용 정책) |
| boardapp/support/ | 문자열, 페이징, 날짜, 파일 이름, 비밀번호 해시, IP 허용 목록 |
| boardapp/web/ | Flask 블루프린트 (REST API) 와 오류 처리 |
| boardapp/sql/ | schema.sql, data.sql |
| scripts/ | 운영 스크립트 (고아 첨부파일 정리, 회원 CSV 내보내기) |
| tests/ | pytest |

## API 요약

- `POST /api/members` 가입, `POST /api/members/login`, `POST /api/members/logout`, `GET/PUT /api/members/me`
- `GET/POST /api/posts`, `GET/PUT/DELETE /api/posts/<id>`, `POST /api/posts/<id>/like`
- `GET/POST /api/posts/<id>/comments`, `DELETE /api/comments/<id>`
- `GET /api/categories`, `GET /api/search?q=`, `POST /api/posts/<id>/attachments`, `GET /api/attachments/<id>`
- `GET /api/admin/stats`, `GET /api/admin/audit`, `GET /api/admin/reports/posts.csv`,
  `POST /api/admin/posts/<id>/hide`, `POST /api/admin/members/<id>/deactivate`
