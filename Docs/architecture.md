# 게시판 서비스 설계 (초안)

학습용 게시판 REST 서비스. Spring Boot 3.5 / Java 17 / Maven / H2 메모리 DB / JdbcTemplate.
BadCode 브랜치와 GoodCode 브랜치는 같은 설계를 공유한다.

## 패키지

| 패키지 | 역할 | 주요 클래스 |
|---|---|---|
| `com.example.board` | 진입점 | BoardApplication |
| `config` | 설정 바인딩, MVC/스케줄러/빈 등록, 레거시 상수 | AppProperties, WebConfig, SchedulingConfig, SupportConfig, BoardDefaults, ErrorCodes |
| `domain` | 엔티티와 값 | AbstractEntity, Member, Post, Comment, Category, Attachment, AuditEvent(record), Notification(record), PostStatus, MemberRole, NotificationType |
| `repository` | JdbcTemplate 저장소 + 레거시 통계 DAO | MemberRepository, PostRepository, CommentRepository, CategoryRepository, AttachmentRepository, AuditRepository, StatisticsDao(DataSource 직접 사용), DailyCount |
| `service` | 업무 로직, 예외 | MemberService, PostService, CommentService, CategoryService, ContentPolicy, AttachmentService(파일 IO), SearchService, NotificationService(스레드/실행기), ViewCountBuffer, AuditService, StatisticsService, ReportService, BoardException 계층 |
| `web` | REST 컨트롤러, 예외 처리, 인터셉터 | MemberController, PostController, CommentController, CategoryController, AttachmentController, SearchController, AdminController, GlobalExceptionHandler, AdminIpInterceptor |
| `web.dto` | 요청/응답 record | MemberJoinRequest, PostCreateRequest, PostResponse, PageResponse ... |
| `support` | 유틸리티 | TextUtils, HtmlSanitizer, PageQuery, PageNumbers(Iterable), IpAddressMatcher(CIDR), ClientIpResolver, DateUtils, PasswordHasher, FileNames, CsvWriter, CountingOutputStream, KeywordHighlighter, LruCache(@ThreadSafe), RequestRateLimiter(@ThreadSafe), ThreadSafe(표시용 애너테이션) |

## 데이터 (schema.sql)

`members`, `categories`, `posts`(status 한 글자 코드, 태그는 쉼표 문자열), `comments`(parent_id 로 한 단계 답글),
`attachments`(파일은 업로드 디렉터리, 메타데이터만 DB), `post_likes`(회원당 1회), `audit_events`.
`data.sql` 에 분류 4개, 회원 3명(admin/user1/user2), 글 4개, 댓글 3개가 들어 있다.

## 주요 흐름

- **글쓰기**: PostController -> RequestRateLimiter(IP 별 분당 30회) -> PostService.create -> CategoryService.canWrite
  (공지는 MANAGER 이상) -> ContentPolicy.checkPost(길이, 금칙어, 링크 수, 태그 제거) -> PostRepository.insert.
- **조회**: PostService.getPost -> LruCache(200건) -> ViewCountBuffer.record(회원/IP 별 1회) -> 10초마다 DB 반영.
- **댓글**: CommentService.addComment -> NotificationService.publish (수신함은 즉시, 외부 발송은 작업 스레드에서
  비동기, 실패 시 boardScheduler 로 재시도).
- **첨부**: AttachmentService.store (확장자 허용 목록, 크기 제한, UUID 저장 이름, 경로 이탈 방지), preview(skip 후 일부 읽기).
- **검색**: SearchService.search (ILIKE, 제목 가중치 정렬, KeywordHighlighter 로 강조), 인기 검색어 집계.
- **관리자**: AdminIpInterceptor(허용 IP 대역) -> 통계(StatisticsDao 집계 쿼리), 감사 로그(AuditService 가 메모리
  큐에 모아 5초마다 일괄 저장), 숨김/권한 변경/정지, CSV 내보내기(CountingOutputStream + CsvWriter), 월간 리포트.

## 동시성

- NotificationService: 고정 크기 작업 스레드 풀 + 공용 ScheduledExecutorService(SchedulingConfig) 재시도.
- ViewCountBuffer, RequestRateLimiter, LruCache: `@ThreadSafe` 로 표시하고 lock 객체/동시성 컬렉션으로 보호.

## 테스트

JUnit 5 (단위, Mockito, @Nested, @SpringBootTest + TestRestTemplate 통합) 와 레거시 JUnit 4 테스트 2개
(LegacyNotificationServiceTest, LegacyReportServiceTest; junit-vintage-engine 으로 실행, Mockito.mock 사용).
IP 를 코드에 쓰지 않기 위해 IP 테스트 값은 `src/test/resources/ip-fixtures.properties` 에 둔다.

## 다른 언어 구현

Java 와 같은 도메인을 언어마다 그 언어다운 구조로 다시 만들었습니다.

| 언어 | 구조 | 데이터 |
|---|---|---|
| JavaScript | Express 라우터 → 서비스 → 메모리 저장소, `node:test` | 메모리 |
| Python | Flask 블루프린트 → 서비스 → DAO, pytest | sqlite3 |
| C# | ASP.NET Core 컨트롤러 → 서비스 → 저장소, xUnit (단위 + 통합) | SQLite |
| C++ | 코어 라이브러리 + CLI(`board demo/search/stats/export`) + 자체 테스트 실행기, 알림 워커 스레드 | 메모리 + 파일 내보내기 |
| C (C99) | 정적 라이브러리 `libboard.a` + 관리 CLI + 자체 테스트 실행기 | 메모리 + 파일 |
| SQL | 스키마, 시드, 뷰, 조회 카탈로그, 야간 배치, 통계 배치, 관리자 리포트, 행 수 검증 스크립트 | PostgreSQL 16 |
