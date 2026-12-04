# Code smell 분류표

이 저장소에서 쓰는 분류코드입니다. 코드는 제가 공부하면서 영역별로 붙인 번호이며, 특정 도구의 규칙 번호가 아닙니다.
분류 16개 영역, smell 99종, BadCode 에 심은 위치 263곳.

위치는 `BadCode` 브랜치 기준이며 `java/board/src/` 아래 경로입니다. 줄 번호는 `[BadCode]` 주석 바로 다음 줄입니다.

## RES - 자원 관리

| 코드 | smell | 왜 문제인가 | 개선 방향 | BadCode 위치 |
|---|---|---|---|---|
| RES-01 | DB 연결·문장 객체를 닫지 않음 | 예외 경로에서 커넥션이 반환되지 않아 풀 고갈로 이어진다 | try-with-resources 로 Connection/Statement/ResultSet 을 닫는다 | `main/java/com/example/board/repository/StatisticsDao.java:51`<br>`main/java/com/example/board/repository/StatisticsDao.java:53`<br>`main/java/com/example/board/repository/StatisticsDao.java:118`<br>`main/java/com/example/board/repository/StatisticsDao.java:120`<br>`main/java/com/example/board/repository/StatisticsDao.java:137`<br>`main/java/com/example/board/repository/StatisticsDao.java:139` |
| RES-02 | 파일 스트림을 닫지 않음 | 파일 핸들이 누수되어 파일 잠금·핸들 고갈이 생긴다 | try-with-resources 로 스트림을 닫는다 | `main/java/com/example/board/service/AttachmentService.java:127`<br>`main/java/com/example/board/service/ReportService.java:133`<br>`test/java/com/example/board/support/IpAddressMatcherTest.java:21` |
| RES-03 | 한 바이트씩만 쓰는 출력 스트림 | 배열 쓰기를 1바이트 write 반복으로 처리해 매우 느리다 | write(byte[], int, int) 를 재정의해 한 번에 쓴다 | `main/java/com/example/board/service/ReportService.java:164`<br>`main/java/com/example/board/support/CountingOutputStream.java:11` |

## NUL - null 처리

| 코드 | smell | 왜 문제인가 | 개선 방향 | BadCode 위치 |
|---|---|---|---|---|
| NUL-01 | equals 에 null 을 넘겨 비교 | x.equals(null) 은 항상 false 이고 x 가 null 이면 예외다 | x == null / Objects.isNull 로 검사한다 | `main/java/com/example/board/service/ViewCountBuffer.java:75`<br>`main/java/com/example/board/support/TextUtils.java:150`<br>`main/java/com/example/board/web/MemberController.java:84` |
| NUL-02 | 불완전한 null 검사 | &&·|| 를 잘못 써 null 인 경우에도 역참조가 일어난다 | null 검사와 사용을 올바른 단락 평가 순서로 쓴다 | `main/java/com/example/board/domain/PostStatus.java:38`<br>`main/java/com/example/board/service/ContentPolicy.java:79`<br>`main/java/com/example/board/support/FileNames.java:21` |
| NUL-03 | 사용한 뒤에 하는 null 검사 | 역참조 후 null 을 검사해 검사가 의미 없다 | 사용하기 전에 검사하거나 검사를 없앤다 | `main/java/com/example/board/service/CommentService.java:71`<br>`main/java/com/example/board/service/NotificationService.java:76`<br>`main/java/com/example/board/support/FileNames.java:60` |
| NUL-04 | NullPointerException 을 직접 던짐 | 의도한 검증 실패인지 버그인지 구분되지 않는다 | IllegalArgumentException 등 의미 있는 예외나 Objects.requireNonNull 을 쓴다 | `main/java/com/example/board/service/MemberService.java:134`<br>`main/java/com/example/board/service/ViewCountBuffer.java:51`<br>`main/java/com/example/board/support/PasswordHasher.java:25` |
| NUL-05 | 결과가 정해진 null 검사 | 절대 null 이 될 수 없는 값을 검사해 죽은 코드가 생긴다 | 불필요한 검사를 지운다 | `main/java/com/example/board/service/AttachmentService.java:78`<br>`main/java/com/example/board/service/PostService.java:76`<br>`main/java/com/example/board/support/PasswordHasher.java:30` |

## EXC - 예외 처리

| 코드 | smell | 왜 문제인가 | 개선 방향 | BadCode 위치 |
|---|---|---|---|---|
| EXC-01 | finally 안의 return/throw | 앞서 발생한 예외를 삼켜 원인이 사라진다 | finally 에서는 정리만 하고 반환·예외는 try 안에서 처리한다 | `main/java/com/example/board/service/AuditService.java:88`<br>`main/java/com/example/board/support/CsvWriter.java:86` |
| EXC-02 | throws Exception 같은 포괄적 선언 | 호출자가 무엇을 처리해야 하는지 알 수 없다 | 실제로 던지는 구체 예외만 선언한다 | `main/java/com/example/board/repository/StatisticsDao.java:156`<br>`test/java/com/example/board/web/BoardApiIntegrationTest.java:36` |
| EXC-03 | 최상위 예외 타입을 직접 던짐 | Exception/RuntimeException 을 던지면 구분된 처리가 불가능하다 | 도메인 예외나 표준 구체 예외를 던진다 | `main/java/com/example/board/service/AttachmentService.java:202`<br>`main/java/com/example/board/service/MemberService.java:78`<br>`main/java/com/example/board/support/PasswordHasher.java:68` |
| EXC-04 | 숫자 변환 예외를 처리하지 않음 | 외부 입력을 parseInt 하다 NumberFormatException 으로 요청이 실패한다 | NumberFormatException 을 잡아 기본값이나 입력 오류로 바꾼다 | `main/java/com/example/board/support/DateUtils.java:135`<br>`main/java/com/example/board/support/PageQuery.java:57`<br>`main/java/com/example/board/web/AdminController.java:80` |
| EXC-05 | 빈 catch 블록 | 예외를 조용히 삼켜 장애 원인을 찾을 수 없다 | 로그를 남기고 적절한 예외로 바꾸거나 다시 던진다 | `main/java/com/example/board/service/AttachmentService.java:220`<br>`main/java/com/example/board/service/NotificationService.java:147`<br>`main/java/com/example/board/web/AdminController.java:145` |
| EXC-06 | 빈 finally 블록 | 아무 일도 하지 않는 블록이 의도를 흐린다 | 블록을 지운다 | `main/java/com/example/board/repository/StatisticsDao.java:107`<br>`main/java/com/example/board/service/AuditService.java:59` |
| EXC-07 | 빈 try 블록 | 보호할 코드가 없는 try 는 의미가 없다 | 블록을 지우거나 필요한 코드를 넣는다 | `main/java/com/example/board/service/ReportService.java:147`<br>`main/java/com/example/board/web/AttachmentController.java:49` |

## CON - 동시성

| 코드 | smell | 왜 문제인가 | 개선 방향 | BadCode 위치 |
|---|---|---|---|---|
| CON-01 | 이중 검사 잠금(double-checked locking) | volatile 없이 쓰면 덜 초기화된 객체가 보일 수 있다 | 홀더 클래스 지연 초기화나 volatile/불변 객체를 쓴다 | `main/java/com/example/board/service/ContentPolicy.java:117`<br>`main/java/com/example/board/service/StatisticsService.java:123`<br>`main/java/com/example/board/support/DateUtils.java:50` |
| CON-02 | ThreadGroup 사용 | ThreadGroup 은 설계 결함이 많고 사실상 폐기된 API 다 | ExecutorService 로 스레드를 관리한다 | `main/java/com/example/board/config/SchedulingConfig.java:25`<br>`main/java/com/example/board/service/NotificationService.java:246` |
| CON-03 | Thread.run() 직접 호출 | 새 스레드가 아니라 현재 스레드에서 실행된다 | start() 를 호출하거나 Executor 에 제출한다 | `main/java/com/example/board/service/NotificationService.java:143`<br>`main/java/com/example/board/service/ViewCountBuffer.java:96` |
| CON-04 | 메서드 전체 synchronized | 잠금 범위가 넓어 경합이 커지고 외부에서 같은 모니터를 잡을 수 있다 | 전용 잠금 객체로 필요한 구간만 동기화한다 | `main/java/com/example/board/support/CsvWriter.java:32`<br>`main/java/com/example/board/support/RequestRateLimiter.java:31` |
| CON-05 | 빈 synchronized 블록 | 아무것도 보호하지 않는 동기화 블록이다 | 블록을 지우거나 보호할 코드를 넣는다 | `main/java/com/example/board/support/LruCache.java:65`<br>`main/java/com/example/board/support/RequestRateLimiter.java:47` |
| CON-06 | 스레드 안전 클래스의 동기화되지 않은 접근 | thread-safe 로 표시한 클래스에서 공유 상태를 잠금 없이 읽고 쓴다 | 모든 접근을 같은 잠금으로 보호하거나 동시성 타입을 쓴다 | `main/java/com/example/board/support/LruCache.java:72`<br>`main/java/com/example/board/support/RequestRateLimiter.java:58` |
| CON-07 | 안전하지 않은 공개(publication) | 스레드 안전 클래스의 필드가 final/volatile 이 아니라 초기값이 안 보일 수 있다 | 필드를 final 로 만들거나 동시성 타입을 쓴다 | `main/java/com/example/board/service/ViewCountBuffer.java:28`<br>`main/java/com/example/board/support/RequestRateLimiter.java:14` |
| CON-08 | 코어 스레드 0개인 스케줄러 | ScheduledThreadPoolExecutor(0) 은 작업을 실행하지 못할 수 있다 | 코어 스레드 수를 1 이상으로 준다 | `main/java/com/example/board/config/SchedulingConfig.java:27`<br>`test/java/com/example/board/service/LegacyNotificationServiceTest.java:52` |

## STR - 문자열

| 코드 | smell | 왜 문제인가 | 개선 방향 | BadCode 위치 |
|---|---|---|---|---|
| STR-01 | 문자열 리터럴로 new String 생성 | 같은 문자열을 불필요하게 복사한다 | 리터럴이나 기존 문자열을 그대로 쓴다 | `main/java/com/example/board/service/SearchService.java:56`<br>`main/java/com/example/board/support/TextUtils.java:52`<br>`main/java/com/example/board/web/GlobalExceptionHandler.java:91` |
| STR-02 | + 로 문자열 누적 | 반복 연결마다 새 문자열이 만들어진다 | StringBuilder·String.format·로거 파라미터를 쓴다 | `main/java/com/example/board/repository/PostRepository.java:63`<br>`main/java/com/example/board/repository/StatisticsDao.java:33`<br>`main/java/com/example/board/service/ReportService.java:121`<br>`main/java/com/example/board/support/CsvWriter.java:38`<br>`main/java/com/example/board/support/TextUtils.java:123`<br>`main/java/com/example/board/web/GlobalExceptionHandler.java:72`<br>`main/java/com/example/board/web/GlobalExceptionHandler.java:81`<br>`main/java/com/example/board/web/GlobalExceptionHandler.java:88` |
| STR-03 | append 인자 안에서 다시 문자열 연결 | StringBuilder 를 쓰면서 인자에서 + 로 임시 문자열을 만든다 | append 를 이어서 호출한다 | `main/java/com/example/board/support/TextUtils.java:123`<br>`main/java/com/example/board/web/GlobalExceptionHandler.java:72` |
| STR-04 | trim() 후 length() 로 빈 문자열 검사 | 검사만을 위해 새 문자열을 만든다 | isBlank() 등 전용 메서드를 쓴다 | `main/java/com/example/board/service/MemberService.java:143`<br>`main/java/com/example/board/service/SearchService.java:52`<br>`main/java/com/example/board/support/TextUtils.java:35` |
| STR-05 | 비교를 위한 대소문자 변환 | toLowerCase().equals() 는 문자열을 새로 만들고 로케일 문제도 있다 | equalsIgnoreCase 를 쓴다 | `main/java/com/example/board/service/CategoryService.java:39`<br>`main/java/com/example/board/service/SearchService.java:86`<br>`main/java/com/example/board/support/FileNames.java:44` |
| STR-06 | 비효율적인 빈 문자열 검사 | equals("") 나 length() 비교 대신 의도가 드러나는 방법이 있다 | isEmpty() 를 쓴다 | `main/java/com/example/board/service/ContentPolicy.java:66`<br>`main/java/com/example/board/support/TextUtils.java:31`<br>`main/java/com/example/board/web/dto/MemberResponse.java:20` |
| STR-07 | 이어 붙인 리터럴 사이 공백 누락 | 줄을 나눠 이은 문자열에서 단어가 붙어 버린다 | 경계에 공백을 넣는다 | `main/java/com/example/board/repository/PostRepository.java:63`<br>`main/java/com/example/board/repository/StatisticsDao.java:33`<br>`main/java/com/example/board/web/GlobalExceptionHandler.java:88` |
| STR-08 | 정규식이 아닌 인자로 replaceAll 사용 | 단순 치환에 정규식 엔진을 쓰고 특수문자 해석 위험이 있다 | replace 를 쓴다 | `main/java/com/example/board/service/ContentPolicy.java:129`<br>`main/java/com/example/board/support/HtmlSanitizer.java:29` |
| STR-09 | 형식 문자열의 인자 부족 | 자리표시자보다 인자가 적어 실행 중 예외가 난다 | 자리표시자와 인자 수를 맞춘다 | `main/java/com/example/board/domain/Member.java:120`<br>`main/java/com/example/board/service/MemberService.java:56`<br>`main/java/com/example/board/support/DateUtils.java:93` |
| STR-10 | 쓰이지 않는 형식 인자 | 넘긴 인자가 출력에 나오지 않아 의도와 다르다 | 자리표시자를 추가하거나 인자를 지운다 | `main/java/com/example/board/domain/Member.java:96`<br>`main/java/com/example/board/service/PostService.java:135`<br>`main/java/com/example/board/support/DateUtils.java:35` |
| STR-11 | 문자열 안의 보이지 않는 제어 문자 | 눈에 보이지 않는 문자가 비교·출력을 망가뜨린다 | 이스케이프(\u200B 등)로 명시하거나 지운다 | `main/java/com/example/board/service/ContentPolicy.java:32`<br>`main/java/com/example/board/support/TextUtils.java:17` |

## NUM - 숫자와 래퍼 타입

| 코드 | smell | 왜 문제인가 | 개선 방향 | BadCode 위치 |
|---|---|---|---|---|
| NUM-01 | BigDecimal(double) 생성자 | 이진 부동소수 오차가 그대로 들어간다 | BigDecimal.valueOf 나 문자열 생성자를 쓴다 | `main/java/com/example/board/service/AttachmentService.java:88`<br>`main/java/com/example/board/service/ReportService.java:110` |
| NUM-02 | new Integer(...) 로 래퍼 생성 | 캐시를 쓰지 않고 매번 객체를 만든다(폐기 예정 API) | Integer.valueOf 나 기본형을 쓴다 | `main/java/com/example/board/repository/StatisticsDao.java:144`<br>`main/java/com/example/board/service/SearchService.java:59` |
| NUM-03 | new Long(...) 으로 래퍼 생성 | 캐시를 쓰지 않고 매번 객체를 만든다(폐기 예정 API) | Long.valueOf 나 기본형을 쓴다 | `main/java/com/example/board/repository/PostRepository.java:88`<br>`main/java/com/example/board/web/PostController.java:85` |
| NUM-04 | new Short(...) 로 래퍼 생성 | 캐시를 쓰지 않고 매번 객체를 만든다(폐기 예정 API) | Short.valueOf 나 기본형을 쓴다 | `main/java/com/example/board/domain/Category.java:62`<br>`main/java/com/example/board/service/NotificationService.java:86` |
| NUM-05 | 불필요한 래퍼 객체 생성 | 기본형으로 충분한 곳에 래퍼 객체를 만든다 | 기본형이나 valueOf 를 쓴다 | `main/java/com/example/board/domain/Category.java:62`<br>`main/java/com/example/board/domain/Member.java:25`<br>`main/java/com/example/board/repository/PostRepository.java:88`<br>`main/java/com/example/board/repository/StatisticsDao.java:144`<br>`main/java/com/example/board/service/ContentPolicy.java:56`<br>`main/java/com/example/board/service/NotificationService.java:86`<br>`main/java/com/example/board/service/SearchService.java:59`<br>`main/java/com/example/board/support/DateUtils.java:145`<br>`main/java/com/example/board/support/FileNames.java:37`<br>`main/java/com/example/board/support/PageQuery.java:41`<br>`main/java/com/example/board/web/MemberController.java:94`<br>`main/java/com/example/board/web/PostController.java:85` |
| NUM-06 | Boolean 래퍼 객체 생성 | 참/거짓 두 값뿐인데 객체를 새로 만든다 | boolean 기본형이나 Boolean.TRUE/FALSE 를 쓴다 | `main/java/com/example/board/domain/Member.java:25`<br>`main/java/com/example/board/service/ContentPolicy.java:56`<br>`main/java/com/example/board/support/FileNames.java:37` |
| NUM-07 | 자료형 폭 이상의 시프트 | int 를 32 이상 시프트하면 의도와 다른 값이 나온다 | long 으로 계산하거나 시프트 거리를 바로잡는다 | `main/java/com/example/board/support/IpAddressMatcher.java:47`<br>`main/java/com/example/board/support/PasswordHasher.java:60` |

## CTL - 제어 흐름

| 코드 | smell | 왜 문제인가 | 개선 방향 | BadCode 위치 |
|---|---|---|---|---|
| CTL-01 | 흐름을 흐리는 break/continue | 반복문 중간 탈출이 흐름을 읽기 어렵게 만든다 | 조건을 반복 조건이나 메서드로 옮긴다 | `main/java/com/example/board/service/CommentService.java:66`<br>`main/java/com/example/board/service/CommentService.java:116`<br>`main/java/com/example/board/service/StatisticsService.java:95`<br>`main/java/com/example/board/support/TextUtils.java:135` |
| CTL-02 | 중괄호 없는 while | 본문 범위가 헷갈리고 수정 시 버그가 생긴다 | 항상 중괄호를 쓴다 | `main/java/com/example/board/service/AuditService.java:71`<br>`main/java/com/example/board/service/ContentPolicy.java:99`<br>`main/java/com/example/board/support/KeywordHighlighter.java:43` |
| CTL-03 | default 없는 switch | 예상하지 못한 값이 조용히 무시된다 | default 를 두어 처리하거나 예외를 던진다 | `main/java/com/example/board/domain/MemberRole.java:36`<br>`main/java/com/example/board/domain/NotificationType.java:15`<br>`main/java/com/example/board/service/NotificationService.java:81`<br>`main/java/com/example/board/service/NotificationService.java:217`<br>`main/java/com/example/board/web/AdminController.java:108` |
| CTL-04 | 실수형 반복 카운터 | 부동소수 오차로 반복 횟수가 달라진다 | 정수 카운터로 반복하고 값을 계산한다 | `main/java/com/example/board/service/NotificationService.java:197`<br>`main/java/com/example/board/support/DateUtils.java:105` |
| CTL-05 | 결과가 늘 같은 조건문 | 항상 참/거짓인 조건이 죽은 코드를 만든다 | 조건을 지우고 실제 흐름만 남긴다 | `main/java/com/example/board/service/AuditService.java:43`<br>`main/java/com/example/board/service/CommentService.java:76`<br>`main/java/com/example/board/support/TextUtils.java:143`<br>`main/java/com/example/board/web/GlobalExceptionHandler.java:50` |
| CTL-06 | 합칠 수 있는 중첩 if | 불필요한 중첩이 가독성을 떨어뜨린다 | 조건을 && 로 합친다 | `main/java/com/example/board/service/PostService.java:118`<br>`main/java/com/example/board/service/ViewCountBuffer.java:107`<br>`main/java/com/example/board/support/FileNames.java:25` |
| CTL-07 | 헷갈리는 반복 변수 갱신 | for 의 증감부에서 메서드 호출 등으로 루프 변수를 바꿔 흐름이 숨는다 | while 로 바꾸고 본문에서 명시적으로 갱신한다 | `main/java/com/example/board/service/ReportService.java:79`<br>`main/java/com/example/board/support/CsvWriter.java:53` |
| CTL-08 | 바뀌지 않는 반복 조건 | 조건 변수가 반복 안에서 바뀌지 않아 무한 루프나 죽은 코드가 된다 | 조건을 바꾸는 코드나 명시적 종료를 넣는다 | `main/java/com/example/board/service/NotificationService.java:115`<br>`main/java/com/example/board/support/CsvWriter.java:123` |
| CTL-09 | 아무 효과 없는 continue | do-while(false) 안 continue 는 반복하지 않고 빠져나간다 | 의도한 분기를 if/return 으로 쓴다 | `main/java/com/example/board/service/CommentService.java:66`<br>`main/java/com/example/board/support/TextUtils.java:135` |
| CTL-10 | 쓰이지 않는 레이블 | 참조되지 않는 레이블이 혼란만 준다 | 레이블을 지운다 | `main/java/com/example/board/service/StatisticsService.java:81`<br>`main/java/com/example/board/support/CsvWriter.java:35` |

## BLK - 빈 코드와 불필요한 코드

| 코드 | smell | 왜 문제인가 | 개선 방향 | BadCode 위치 |
|---|---|---|---|---|
| BLK-01 | 설명 없는 빈 메서드 | 의도적으로 비웠는지 구현을 빠뜨렸는지 알 수 없다 | 이유를 주석으로 남기거나 예외를 던진다 | `main/java/com/example/board/config/WebConfig.java:29`<br>`main/java/com/example/board/service/LogNotificationSender.java:42`<br>`main/java/com/example/board/web/GlobalExceptionHandler.java:39` |
| BLK-02 | 빈 문장(;;) | 의미 없는 세미콜론이 코드에 남아 있다 | 지운다 | `main/java/com/example/board/config/AppProperties.java:25`<br>`main/java/com/example/board/service/ReportService.java:117` |
| BLK-03 | 의미 없는 중괄호 블록 | 흐름 제어와 무관한 블록이 구조를 헷갈리게 한다 | 블록을 풀거나 메서드로 뽑는다 | `main/java/com/example/board/domain/Post.java:115`<br>`main/java/com/example/board/service/CommentService.java:85` |
| BLK-04 | 빈 if 블록 | 조건만 있고 할 일이 없다 | 조건을 뒤집어 필요한 분기만 남긴다 | `main/java/com/example/board/service/PostService.java:84`<br>`main/java/com/example/board/support/FileNames.java:64` |
| BLK-05 | 빈 인스턴스 초기화 블록 | 아무 일도 하지 않는 초기화 블록이다 | 지운다 | `main/java/com/example/board/domain/Member.java:19`<br>`main/java/com/example/board/support/LruCache.java:22` |
| BLK-06 | 빈 static 블록 | 아무 일도 하지 않는 정적 초기화 블록이다 | 지운다 | `main/java/com/example/board/support/HtmlSanitizer.java:14`<br>`main/java/com/example/board/support/TextUtils.java:21` |
| BLK-07 | 빈 switch | 분기가 하나도 없는 switch 다 | 지우거나 필요한 case 를 채운다 | `main/java/com/example/board/domain/MemberRole.java:36`<br>`main/java/com/example/board/service/NotificationService.java:81` |
| BLK-08 | 빈 반복문 | 본문 없는 반복은 의도를 숨기고 바쁜 대기가 되기도 한다 | 의도를 드러내는 코드로 바꾼다 | `main/java/com/example/board/service/ContentPolicy.java:108`<br>`main/java/com/example/board/support/CsvWriter.java:105` |

## COL - 컬렉션과 배열

| 코드 | smell | 왜 문제인가 | 개선 방향 | BadCode 위치 |
|---|---|---|---|---|
| COL-01 | toArray() 결과를 배열 타입으로 캐스팅 | Object[] 를 구체 배열로 캐스팅하면 실행 중 예외가 난다 | toArray(new T[0]) 을 쓴다 | `main/java/com/example/board/service/ContentPolicy.java:87`<br>`main/java/com/example/board/service/SearchService.java:95`<br>`main/java/com/example/board/support/TextUtils.java:115` |
| COL-02 | 반복문으로 배열 복사 | 직접 복사는 느리고 실수하기 쉽다 | System.arraycopy·Arrays.copyOf 를 쓴다 | `main/java/com/example/board/support/IpAddressMatcher.java:79`<br>`main/java/com/example/board/support/TextUtils.java:97` |
| COL-03 | 추상 컬렉션을 구체 타입으로 캐스팅 | 구현이 바뀌면 깨지고 추상화를 무너뜨린다 | 인터페이스 타입으로 다루거나 복사본을 만든다 | `main/java/com/example/board/service/CommentService.java:101`<br>`main/java/com/example/board/service/StatisticsService.java:74`<br>`main/java/com/example/board/support/TextUtils.java:101` |
| COL-04 | 채우기만 하고 읽지 않는 컬렉션 | 쓸모없는 데이터가 메모리를 차지한다 | 컬렉션을 지우거나 실제로 사용한다 | `main/java/com/example/board/repository/StatisticsDao.java:96`<br>`main/java/com/example/board/service/AuditService.java:77`<br>`main/java/com/example/board/service/CommentService.java:105` |
| COL-05 | 읽기만 하고 채우지 않는 컬렉션 | 항상 비어 있어 조회 결과가 늘 없다 | 채우는 코드를 넣거나 컬렉션을 지운다 | `main/java/com/example/board/repository/PostRepository.java:44`<br>`main/java/com/example/board/service/SearchService.java:82` |
| COL-06 | keySet 순회 후 get 조회 | 키마다 다시 조회해 두 번 찾는다 | entrySet 으로 순회한다 | `main/java/com/example/board/repository/StatisticsDao.java:73`<br>`main/java/com/example/board/service/StatisticsService.java:110` |
| COL-07 | 타입이 다른 키로 컬렉션 조회 | Long 키 맵을 Integer 로 조회하는 식이라 늘 실패한다 | 키 타입을 맞춘다 | `main/java/com/example/board/repository/StatisticsDao.java:151`<br>`main/java/com/example/board/service/ViewCountBuffer.java:89` |
| COL-08 | 타입이 다른 원소로 컬렉션 수정 | remove/contains 에 다른 타입을 넘겨 아무 일도 일어나지 않는다 | 원소 타입을 맞춘다 | `main/java/com/example/board/service/CommentService.java:124`<br>`main/java/com/example/board/service/SearchService.java:110` |
| COL-09 | Iterator 를 감싼 Iterable | 한 번만 순회할 수 있는 Iterable 이 만들어진다 | 매번 새 Iterator 를 만들거나 컬렉션을 노출한다 | `main/java/com/example/board/support/KeywordHighlighter.java:60`<br>`main/java/com/example/board/support/PageNumbers.java:46` |
| COL-10 | Iterable 을 겸하는 Iterator | iterator() 가 자기 자신을 돌려줘 두 번째 순회가 비어 있다 | Iterator 와 Iterable 을 분리한다 | `main/java/com/example/board/support/CsvWriter.java:136`<br>`main/java/com/example/board/support/PageNumbers.java:62` |

## OOP - 클래스 설계

| 코드 | smell | 왜 문제인가 | 개선 방향 | BadCode 위치 |
|---|---|---|---|---|
| OOP-01 | 상수 전용 인터페이스 | 상수를 쓰려고 인터페이스를 구현하면 공개 API 가 오염된다 | final 클래스의 상수나 enum 으로 옮기고 정적 참조한다 | `main/java/com/example/board/config/BoardDefaults.java:7`<br>`main/java/com/example/board/config/ErrorCodes.java:7`<br>`main/java/com/example/board/config/WebConfig.java:15`<br>`main/java/com/example/board/service/BoardException.java:11` |
| OOP-02 | 추상 메서드 없는 추상 클래스 | 왜 추상인지 알 수 없어 설계 의도가 흐리다 | 확장 지점을 추상 메서드로 만들거나 일반 클래스로 바꾼다 | `main/java/com/example/board/domain/AbstractEntity.java:9`<br>`main/java/com/example/board/service/BoardException.java:11` |
| OOP-03 | equals/hashCode 를 한쪽만 재정의 | 해시 컬렉션에서 같은 객체를 찾지 못한다 | 둘을 함께 재정의한다 | `main/java/com/example/board/domain/Attachment.java:9`<br>`main/java/com/example/board/domain/Category.java:7` |
| OOP-04 | 생성자에서 static 필드 변경 | 인스턴스 생성이 전역 상태를 바꿔 예측하기 어렵다 | 정적 상태는 정적 팩토리나 별도 컴포넌트에서 관리한다 | `main/java/com/example/board/service/NotificationService.java:58`<br>`main/java/com/example/board/support/CsvWriter.java:28` |
| OOP-05 | static 이 아닌 상수 필드 | 인스턴스마다 같은 상수를 들고 있다 | static final 로 선언한다 | `main/java/com/example/board/config/SchedulingConfig.java:19`<br>`main/java/com/example/board/service/ContentPolicy.java:25`<br>`main/java/com/example/board/service/SearchService.java:32` |
| OOP-06 | 흩어진 필드 선언 위치 | 메서드 사이에 필드가 있어 클래스 구조를 파악하기 어렵다 | 필드를 클래스 앞부분에 모은다 | `main/java/com/example/board/domain/Comment.java:84`<br>`main/java/com/example/board/support/CsvWriter.java:79`<br>`main/java/com/example/board/support/LruCache.java:44` |
| OOP-07 | 상위 클래스와 같은 이름의 클래스 | 패키지만 다른 같은 이름이 혼란을 준다 | 역할이 드러나는 다른 이름을 쓴다 | `main/java/com/example/board/service/AttachmentService.java:226`<br>`main/java/com/example/board/support/CountingOutputStream.java:31` |
| OOP-08 | 대소문자만 다른 메서드 이름 | getViewcount/getViewCount 처럼 헷갈려 잘못 호출한다 | 이름을 하나로 정리한다 | `main/java/com/example/board/domain/Post.java:79`<br>`main/java/com/example/board/support/TextUtils.java:39` |
| OOP-09 | 헷갈리는 오버로드 | 박싱 타입만 다른 오버로드는 호출 대상이 정적 타입에 따라 갈린다 | 메서드 이름을 다르게 짓는다 | `main/java/com/example/board/service/PostService.java:170`<br>`main/java/com/example/board/support/TextUtils.java:85` |
| OOP-10 | static 이어도 되는 내부 클래스 | 바깥 인스턴스 참조를 불필요하게 붙들어 메모리 누수 위험이 있다 | static 중첩 클래스로 바꾼다 | `main/java/com/example/board/service/NotificationService.java:233`<br>`main/java/com/example/board/support/RequestRateLimiter.java:63` |
| OOP-11 | 구현할 수 없는 인터페이스 | 접근 불가 메서드 때문에 다른 패키지에서 구현할 수 없다 | 메서드 시그니처를 공개 타입으로 바꾼다 | `main/java/com/example/board/domain/AbstractEntity.java:55`<br>`main/java/com/example/board/support/TextUtils.java:181` |
| OOP-12 | 상속 메서드와 바깥 메서드의 미묘한 호출 | 내부 클래스에서 같은 이름의 상속 메서드가 바깥 메서드를 가린다 | this./Outer.this. 로 명시하거나 이름을 바꾼다 | `main/java/com/example/board/support/CsvWriter.java:171`<br>`main/java/com/example/board/support/LruCache.java:102` |
| OOP-13 | record 에서 무시되는 직렬화 멤버 | record 는 writeObject 등을 쓰지 않아 의도한 직렬화가 안 된다 | 직렬화 커스터마이징 멤버를 지우거나 일반 클래스로 바꾼다 | `main/java/com/example/board/domain/Notification.java:21`<br>`main/java/com/example/board/service/SearchHit.java:18` |

## STY - 가독성

| 코드 | smell | 왜 문제인가 | 개선 방향 | BadCode 위치 |
|---|---|---|---|---|
| STY-01 | 메서드 파라미터 재할당 | 입력값이 중간에 바뀌어 흐름을 따라가기 어렵다 | 새 지역 변수에 담는다 | `main/java/com/example/board/service/PostService.java:102`<br>`main/java/com/example/board/service/SearchService.java:50`<br>`main/java/com/example/board/support/TextUtils.java:66` |
| STY-02 | 단항 연산자 반복 | !!x, - -x 처럼 읽기 어렵고 실수처럼 보인다 | 한 번만 쓰거나 식을 단순화한다 | `main/java/com/example/board/domain/Post.java:102`<br>`main/java/com/example/board/service/ContentPolicy.java:70` |
| STY-03 | 오해를 부르는 들여쓰기 | 중괄호 없는 본문 다음 줄이 같은 블록처럼 보인다 | 중괄호를 쓰고 들여쓰기를 바로잡는다 | `main/java/com/example/board/service/AuditService.java:48`<br>`main/java/com/example/board/support/DateUtils.java:80`<br>`main/java/com/example/board/web/PostController.java:123` |
| STY-04 | 연산자 우선순위와 반대인 공백 | a+b * c 처럼 써서 계산 순서를 잘못 읽게 한다 | 괄호를 쓰고 공백을 우선순위에 맞춘다 | `main/java/com/example/board/config/AppProperties.java:99`<br>`main/java/com/example/board/support/PageNumbers.java:17`<br>`main/java/com/example/board/support/PasswordHasher.java:50` |
| STY-05 | 필드와 헷갈리는 지역 변수 | 필드와 같은 이름의 지역 변수가 필드를 가린다 | 이름을 바꾸거나 this 로 명시한다 | `main/java/com/example/board/service/PostService.java:189`<br>`main/java/com/example/board/service/SearchService.java:68` |

## TYP - 타입 비교와 검사

| 코드 | smell | 왜 문제인가 | 개선 방향 | BadCode 위치 |
|---|---|---|---|---|
| TYP-01 | 객체를 == 로 비교 | 값이 아니라 참조를 비교해 같은 값도 다르다고 나온다 | equals 나 Objects.equals 를 쓴다 | `main/java/com/example/board/domain/Category.java:80`<br>`main/java/com/example/board/service/CategoryService.java:52`<br>`main/java/com/example/board/service/SearchService.java:86` |
| TYP-02 | 결과가 뻔한 instanceof | 항상 참인 타입 검사는 불필요하다 | 검사를 지운다 | `main/java/com/example/board/service/NotificationService.java:184`<br>`main/java/com/example/board/web/GlobalExceptionHandler.java:46` |
| TYP-03 | 서로 모순되는 타입 검사 | 앞의 검사 때문에 뒤의 분기가 절대 실행되지 않는다 | 검사 순서를 바로잡는다 | `main/java/com/example/board/service/NotificationService.java:207`<br>`main/java/com/example/board/web/GlobalExceptionHandler.java:58` |
| TYP-04 | 비교할 수 없는 타입끼리 equals | 타입이 달라 항상 false 다 | 같은 타입의 값을 비교한다 | `main/java/com/example/board/domain/Post.java:127`<br>`main/java/com/example/board/service/PostService.java:151`<br>`main/java/com/example/board/service/ViewCountBuffer.java:54` |

## API - API 사용

| 코드 | smell | 왜 문제인가 | 개선 방향 | BadCode 위치 |
|---|---|---|---|---|
| API-01 | 표준 출력 직접 사용 | System.out/err 는 로그 수준·포맷·저장 위치를 제어할 수 없다 | 로거를 쓴다 | `main/java/com/example/board/BoardApplication.java:17`<br>`main/java/com/example/board/repository/StatisticsDao.java:61`<br>`main/java/com/example/board/service/ReportService.java:153` |
| API-02 | ResultSet.next() 결과 미확인 | 행이 없을 때 예외가 나거나 잘못된 값을 읽는다 | next() 결과를 확인한 뒤 읽는다 | `main/java/com/example/board/repository/StatisticsDao.java:123`<br>`main/java/com/example/board/repository/StatisticsDao.java:161` |
| API-03 | skip() 의 인자·반환값 미확인 | 음수 인자나 실제로 건너뛴 양을 확인하지 않아 위치가 어긋난다 | 인자를 검증하고 반환값을 확인한다 | `main/java/com/example/board/service/AttachmentService.java:129`<br>`main/java/com/example/board/service/AttachmentService.java:152` |

## SEC - 하드코딩

| 코드 | smell | 왜 문제인가 | 개선 방향 | BadCode 위치 |
|---|---|---|---|---|
| SEC-01 | IP 주소 하드코딩 | 환경이 바뀔 때마다 코드를 고쳐야 하고 노출 위험이 있다 | 설정 파일로 옮긴다 | `main/java/com/example/board/config/AppProperties.java:175`<br>`main/java/com/example/board/support/ClientIpResolver.java:24`<br>`main/java/com/example/board/web/AdminIpInterceptor.java:39` |

## DOC - 문서 주석

| 코드 | smell | 왜 문제인가 | 개선 방향 | BadCode 위치 |
|---|---|---|---|---|
| DOC-01 | 던질 수 없는 예외를 적은 @throws | 문서가 실제 동작과 달라 호출자를 오도한다 | 실제로 던지는 예외만 적는다 | `main/java/com/example/board/service/ReportService.java:99`<br>`main/java/com/example/board/support/CsvWriter.java:96`<br>`main/java/com/example/board/web/AttachmentController.java:75` |
| DOC-02 | 존재하지 않는 @param | 없는 파라미터를 설명해 문서가 틀렸다 | 실제 파라미터에 맞춘다 | `main/java/com/example/board/service/MemberService.java:46`<br>`main/java/com/example/board/service/StatisticsService.java:62`<br>`main/java/com/example/board/web/dto/PostResponse.java:18` |

## TST - 테스트 코드

| 코드 | smell | 왜 문제인가 | 개선 방향 | BadCode 위치 |
|---|---|---|---|---|
| TST-01 | @Nested 가 빠진 내부 테스트 클래스 | JUnit 5 가 내부 클래스 테스트를 실행하지 않는다 | @Nested 를 붙인다 | `test/java/com/example/board/service/PostServiceTest.java:74`<br>`test/java/com/example/board/support/TextUtilsTest.java:23`<br>`test/java/com/example/board/support/TextUtilsTest.java:43` |
| TST-02 | 모든 public 메서드를 mock 처리한 테스트 | 하나의 테스트가 너무 많은 것을 검증하거나 실제 객체가 더 적합하다 | 필요한 메서드만 stub 하거나 실제 객체를 쓴다 | `test/java/com/example/board/service/LegacyNotificationServiceTest.java:28`<br>`test/java/com/example/board/service/LegacyReportServiceTest.java:25` |
