# board (JavaScript)

게시판 서비스의 Node.js 구현. Java 버전(`../../java/board`)과 같은 도메인(회원, 게시글, 댓글, 게시판, 첨부 파일, 검색,
알림, 감사 로그, 통계, 관리자 기능)을 Express 4 + 메모리 저장소로 구성했다.

- 실행 환경: Node.js 22, CommonJS (파일에 `'use strict'` 를 두지 않는다), 의존성은 `express` 하나 (버전 고정, `package-lock.json` 포함)
- 실행: `npm install && npm start` (기본 포트 8080, 환경 변수 `PORT`, `BOARD_DATA_DIR`, `BOARD_LOG_LEVEL`, `BOARD_ADMIN_NETWORKS`, `BOARD_SEED`, `BOARD_BANNED_WORDS`)
- 테스트: `npm test` (node:test, HTTP 통합 테스트 포함)

| 경로 | 내용 |
|---|---|
| `src/config` | 상수, 환경 변수 설정 |
| `src/domain` | Post, Member, 댓글/게시판/첨부/감사/알림 엔티티, 게시글 상태 |
| `src/repository` | 메모리 테이블, 저장소, 초기 데이터 |
| `src/service` | 회원/게시글/댓글/첨부/검색/알림/감사/통계/리포트 서비스, 입력 정책, 조회수 버퍼 |
| `src/support` | 문자열, 페이지, HTML, 파일명, IP 대역, 비밀번호, 날짜, CSV, 검색어 강조, 로거 |
| `src/web` | 미들웨어(요청 ID, 인증, 관리자 IP, 오류 처리), 라우터, DTO 변환 |
| `test` | 단위 테스트와 API 통합 테스트 |

API 요약: `POST /api/members`, `POST /api/members/login`, `GET/POST /api/posts`, `GET/PUT/DELETE /api/posts/:id`,
`POST /api/posts/:id/like`, `GET/POST /api/posts/:postId/comments`, `DELETE /api/comments/:id`,
`GET/POST /api/posts/:postId/attachments`, `GET/DELETE /api/attachments/:id`, `GET /api/search?q=`,
`GET/POST/PUT /api/categories`, `/api/admin/*` (허용 IP + 운영자 권한), `GET /health`.
