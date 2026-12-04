# board (PostgreSQL 16)

게시판 서비스(회원, 게시글, 댓글, 카테고리, 첨부, 검색, 알림, 감사 로그, 통계, 관리자)의 DB 스크립트.
Java/Python/C# 등 다른 언어의 board 프로젝트와 같은 도메인을 SQL 로 표현한다.

## 구성

| 경로 | 내용 |
|---|---|
| `sql/01_schema.sql` | 테이블/인덱스 (재실행 가능: 기존 객체를 지우고 다시 만든다) |
| `sql/02_seed.sql` | 기본 데이터 (날짜는 실행 시점 기준 상대값) |
| `sql/03_views.sql` | 목록 화면/회원 활동 뷰 |
| `sql/10_member_queries.sql`, `11_post_queries.sql`, `12_search_queries.sql` | 애플리케이션 조회 쿼리 모음 (예시 파라미터는 리터럴) |
| `sql/20_nightly_batch.sql` | 야간 배치: 로그인 실패 초기화, 휴면 처리, 신고 누적 글 숨김, 알림 정리 |
| `sql/21_statistics_batch.sql` | 통계 배치: 일별 게시 통계, 검색어 집계 |
| `sql/30_admin_reports.sql` | 관리자 리포트 |
| `tests/` | 테스트 보조 함수 + 행 수 검증 |
| `maintenance/legacy/` | 과거에 한 번 운영 반영한 일회성 스크립트 (이력 보관용, **run_all.sh 가 실행하지 않음**) |

## 실행

```
createdb board
./run_all.sh board
```

`sql/*.sql` 을 파일 이름 순서대로 실행한 뒤 `tests/*.sql` 을 실행하고 마지막 줄에 `N passed` 를 출력한다.
하나라도 실패하면 0 이 아닌 종료 코드로 끝난다.

`maintenance/legacy/` 의 스크립트는 반영 당시 스키마/데이터 기준의 일회성 작업이라 다시 실행하지 않는다.
