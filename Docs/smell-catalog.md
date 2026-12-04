# Code smell 분류표

이 저장소에서 쓰는 분류코드입니다. 코드는 공부하면서 영역별로 붙인 번호이며, 특정 도구의 규칙 번호가 아닙니다.
같은 냄새는 언어가 달라도 같은 코드를 씁니다(예: 빈 finally 는 Java·C# 모두 EXC-06).

언어 7개(Java, JavaScript, Python, C#, C++, C (C99), SQL), smell 191종, BadCode 에 심은 위치 555곳.

위치는 `BadCode` 브랜치 기준 경로(`<언어>/board/...`)와 줄 번호입니다. 줄 번호는 `[BadCode]` 주석 바로 다음 줄입니다.

| 언어 | smell 종류 | 위치 |
|---|---|---|
| Java | 99 | 263 |
| JavaScript | 26 | 68 |
| Python | 17 | 44 |
| C# | 23 | 49 |
| C++ | 31 | 64 |
| C (C99) | 22 | 47 |
| SQL | 7 | 20 |

## RES - 자원 관리

| 코드 | smell | 왜 문제인가 | 개선 방향 | 언어 | BadCode 위치 |
|---|---|---|---|---|---|
| RES-01 | DB 연결·명령 객체를 닫지 않음 | 예외 경로에서 연결이 반환되지 않아 풀 고갈로 이어진다 | try-with-resources / using 으로 닫는다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/repository/StatisticsDao.java:51`<br>`java/board/src/main/java/com/example/board/repository/StatisticsDao.java:53`<br>`java/board/src/main/java/com/example/board/repository/StatisticsDao.java:118`<br>`java/board/src/main/java/com/example/board/repository/StatisticsDao.java:120`<br>`java/board/src/main/java/com/example/board/repository/StatisticsDao.java:137`<br>`java/board/src/main/java/com/example/board/repository/StatisticsDao.java:139`<br>`csharp/board/src/Board.Api/Repositories/StatisticsDao.cs:67`<br>`csharp/board/src/Board.Api/Services/LegacyReportExporter.cs:33` |
| RES-02 | 파일 스트림을 닫지 않음 | 파일 핸들이 누수되어 잠금·핸들 고갈이 생긴다 | try-with-resources / using 으로 닫는다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/AttachmentService.java:127`<br>`java/board/src/main/java/com/example/board/service/ReportService.java:133`<br>`java/board/src/test/java/com/example/board/support/IpAddressMatcherTest.java:21`<br>`csharp/board/src/Board.Api/Services/AttachmentService.cs:141`<br>`csharp/board/src/Board.Api/Services/AuditService.cs:93` |
| RES-03 | 한 바이트씩만 쓰는 출력 스트림 | 배열 쓰기를 1바이트 write 반복으로 처리해 매우 느리다 | write(byte[], int, int) 를 재정의해 한 번에 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/ReportService.java:164`<br>`java/board/src/main/java/com/example/board/support/CountingOutputStream.java:11` |
| RES-04 | 소켓을 닫지 않음 | 연결이 누수되어 포트·핸들이 고갈된다 | using/try-finally 로 닫는다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `csharp/board/src/Board.Api/Services/NotificationDispatcher.cs:155`<br>`csharp/board/src/Board.Api/Services/SmtpMailSender.cs:36` |
| RES-05 | 닫은 파일 다시 사용 | fclose 한 FILE* 를 다시 쓰면 정의되지 않은 동작이다 | 닫은 뒤 NULL 로 두고 쓰지 않는다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `c99/board/src/audit.c:137`<br>`c99/board/src/report.c:149` |

## NUL - null 처리

| 코드 | smell | 왜 문제인가 | 개선 방향 | 언어 | BadCode 위치 |
|---|---|---|---|---|---|
| NUL-01 | equals 에 null 을 넘겨 비교 | x.equals(null) 은 항상 false 이고 x 가 null 이면 예외다 | x == null / Objects.isNull 로 검사한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/ViewCountBuffer.java:75`<br>`java/board/src/main/java/com/example/board/support/TextUtils.java:150`<br>`java/board/src/main/java/com/example/board/web/MemberController.java:84` |
| NUL-02 | 불완전한 null 검사 | &&·|| 를 잘못 써 null 인 경우에도 역참조가 일어난다 | null 검사와 사용을 올바른 단락 평가 순서로 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/domain/PostStatus.java:38`<br>`java/board/src/main/java/com/example/board/service/ContentPolicy.java:79`<br>`java/board/src/main/java/com/example/board/support/FileNames.java:21` |
| NUL-03 | 사용한 뒤에 하는 null 검사 | 역참조 후 null 을 검사해 검사가 의미 없다 | 사용하기 전에 검사하거나 검사를 없앤다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/CommentService.java:71`<br>`java/board/src/main/java/com/example/board/service/NotificationService.java:76`<br>`java/board/src/main/java/com/example/board/support/FileNames.java:60` |
| NUL-04 | NullPointerException 을 직접 던짐 | 의도한 검증 실패인지 버그인지 구분되지 않는다 | IllegalArgumentException 등 의미 있는 예외나 Objects.requireNonNull 을 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/MemberService.java:134`<br>`java/board/src/main/java/com/example/board/service/ViewCountBuffer.java:51`<br>`java/board/src/main/java/com/example/board/support/PasswordHasher.java:25` |
| NUL-05 | 결과가 정해진 null 검사 | 절대 null 이 될 수 없는 값을 검사해 죽은 코드가 생긴다 | 불필요한 검사를 지운다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/AttachmentService.java:78`<br>`java/board/src/main/java/com/example/board/service/PostService.java:76`<br>`java/board/src/main/java/com/example/board/support/PasswordHasher.java:30` |

## EXC - 예외 처리

| 코드 | smell | 왜 문제인가 | 개선 방향 | 언어 | BadCode 위치 |
|---|---|---|---|---|---|
| EXC-01 | finally 안의 return/throw | 앞서 발생한 예외를 삼켜 원인이 사라진다 | finally 에서는 정리만 하고 반환·예외는 try 안에서 처리한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/AuditService.java:88`<br>`java/board/src/main/java/com/example/board/support/CsvWriter.java:86`<br>`csharp/board/src/Board.Api/Services/AttachmentService.cs:70`<br>`csharp/board/src/Board.Api/Services/AuditService.cs:55` |
| EXC-02 | throws Exception 같은 포괄적 선언 | 호출자가 무엇을 처리해야 하는지 알 수 없다 | 실제로 던지는 구체 예외만 선언한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/repository/StatisticsDao.java:156`<br>`java/board/src/test/java/com/example/board/web/BoardApiIntegrationTest.java:36` |
| EXC-03 | 최상위 예외 타입을 직접 던짐 | Exception/RuntimeException 을 던지면 구분된 처리가 불가능하다 | 도메인 예외나 표준 구체 예외를 던진다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/AttachmentService.java:202`<br>`java/board/src/main/java/com/example/board/service/MemberService.java:78`<br>`java/board/src/main/java/com/example/board/support/PasswordHasher.java:68` |
| EXC-04 | 숫자 변환 예외를 처리하지 않음 | 외부 입력을 parseInt 하다 NumberFormatException 으로 요청이 실패한다 | NumberFormatException 을 잡아 기본값이나 입력 오류로 바꾼다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/support/DateUtils.java:135`<br>`java/board/src/main/java/com/example/board/support/PageQuery.java:57`<br>`java/board/src/main/java/com/example/board/web/AdminController.java:80` |
| EXC-05 | 빈 catch 블록 | 예외를 조용히 삼켜 장애 원인을 찾을 수 없다 | 로그를 남기고 적절한 예외로 바꾸거나 다시 던진다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/AttachmentService.java:220`<br>`java/board/src/main/java/com/example/board/service/NotificationService.java:147`<br>`java/board/src/main/java/com/example/board/web/AdminController.java:145` |
| EXC-06 | 빈 finally 블록 | 아무 일도 하지 않는 블록이 의도를 흐린다 | 블록을 지운다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/repository/StatisticsDao.java:107`<br>`java/board/src/main/java/com/example/board/service/AuditService.java:59`<br>`csharp/board/src/Board.Api/Data/SchemaInitializer.cs:93`<br>`csharp/board/src/Board.Api/Services/AuditService.cs:100` |
| EXC-07 | 빈 try 블록 | 보호할 코드가 없는 try 는 의미가 없다 | 블록을 지우거나 필요한 코드를 넣는다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/ReportService.java:147`<br>`java/board/src/main/java/com/example/board/web/AttachmentController.java:49`<br>`csharp/board/src/Board.Api/Services/AttachmentService.cs:156`<br>`csharp/board/src/Board.Api/Services/SmtpMailSender.cs:47` |
| EXC-08 | 상위 예외를 먼저 잡는 catch 순서 | 뒤의 구체 예외 catch 가 실행되지 않는다 | 구체 예외부터 잡는다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `csharp/board/src/Board.Api/Services/AttachmentService.cs:182`<br>`csharp/board/src/Board.Api/Services/LegacyReportExporter.cs:40` |
| EXC-09 | 중첩 try | try 안의 try 가 흐름을 복잡하게 만든다 | 메서드로 나누거나 하나로 합친다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `csharp/board/src/Board.Api/Services/AttachmentService.cs:121`<br>`csharp/board/src/Board.Api/Services/NotificationService.cs:97` |
| EXC-10 | 예외를 던지지 않는다고 선언한 함수의 throw | nothrow 함수에서 예외가 나면 프로그램이 종료된다 | 선언을 고치거나 예외를 처리한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `cpp/board/src/legacy/legacy_console.cpp:40`<br>`cpp/board/src/statistics.cpp:41` |
| EXC-11 | 예외 명세와 다른 throw | 선언한 예외 목록에 없는 예외를 던진다 | 명세를 고치거나 noexcept 규칙을 따른다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `cpp/board/src/legacy/legacy_console.cpp:48`<br>`cpp/board/src/statistics.cpp:52` |

## CON - 동시성

| 코드 | smell | 왜 문제인가 | 개선 방향 | 언어 | BadCode 위치 |
|---|---|---|---|---|---|
| CON-01 | 이중 검사 잠금(double-checked locking) | volatile 없이 쓰면 덜 초기화된 객체가 보일 수 있다 | 홀더 클래스 지연 초기화나 volatile/불변 객체를 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/ContentPolicy.java:117`<br>`java/board/src/main/java/com/example/board/service/StatisticsService.java:123`<br>`java/board/src/main/java/com/example/board/support/DateUtils.java:50` |
| CON-02 | ThreadGroup 사용 | ThreadGroup 은 설계 결함이 많고 사실상 폐기된 API 다 | ExecutorService 로 스레드를 관리한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/config/SchedulingConfig.java:25`<br>`java/board/src/main/java/com/example/board/service/NotificationService.java:246` |
| CON-03 | Thread.run() 직접 호출 | 새 스레드가 아니라 현재 스레드에서 실행된다 | start() 를 호출하거나 Executor 에 제출한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/NotificationService.java:143`<br>`java/board/src/main/java/com/example/board/service/ViewCountBuffer.java:96` |
| CON-04 | 메서드 전체 synchronized | 잠금 범위가 넓어 경합이 커지고 외부에서 같은 모니터를 잡을 수 있다 | 전용 잠금 객체로 필요한 구간만 동기화한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/support/CsvWriter.java:32`<br>`java/board/src/main/java/com/example/board/support/RequestRateLimiter.java:31` |
| CON-05 | 빈 synchronized 블록 | 아무것도 보호하지 않는 동기화 블록이다 | 블록을 지우거나 보호할 코드를 넣는다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/support/LruCache.java:65`<br>`java/board/src/main/java/com/example/board/support/RequestRateLimiter.java:47` |
| CON-06 | 스레드 안전 클래스의 동기화되지 않은 접근 | thread-safe 로 표시한 클래스에서 공유 상태를 잠금 없이 읽고 쓴다 | 모든 접근을 같은 잠금으로 보호하거나 동시성 타입을 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/support/LruCache.java:72`<br>`java/board/src/main/java/com/example/board/support/RequestRateLimiter.java:58` |
| CON-07 | 안전하지 않은 공개(publication) | 스레드 안전 클래스의 필드가 final/volatile 이 아니라 초기값이 안 보일 수 있다 | 필드를 final 로 만들거나 동시성 타입을 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/ViewCountBuffer.java:28`<br>`java/board/src/main/java/com/example/board/support/RequestRateLimiter.java:14` |
| CON-08 | 코어 스레드 0개인 스케줄러 | ScheduledThreadPoolExecutor(0) 은 작업을 실행하지 못할 수 있다 | 코어 스레드 수를 1 이상으로 준다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/config/SchedulingConfig.java:27`<br>`java/board/src/test/java/com/example/board/service/LegacyNotificationServiceTest.java:52` |
| CON-09 | 스레드 강제 정지·일시정지 | Abort/Suspend 는 잠금을 쥔 채 멈춰 교착을 만든다 | 취소 토큰으로 협조적으로 멈춘다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `csharp/board/src/Board.Api/Services/NotificationDispatcher.cs:79`<br>`csharp/board/src/Board.Api/Services/NotificationDispatcher.cs:94`<br>`csharp/board/src/Board.Api/Services/ReindexJob.cs:60` |

## STR - 문자열

| 코드 | smell | 왜 문제인가 | 개선 방향 | 언어 | BadCode 위치 |
|---|---|---|---|---|---|
| STR-01 | 문자열 리터럴로 new String 생성 | 같은 문자열을 불필요하게 복사한다 | 리터럴이나 기존 문자열을 그대로 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/SearchService.java:56`<br>`java/board/src/main/java/com/example/board/support/TextUtils.java:52`<br>`java/board/src/main/java/com/example/board/web/GlobalExceptionHandler.java:91` |
| STR-02 | + 로 문자열 누적 | 반복 연결마다 새 문자열이 만들어진다 | StringBuilder·String.format·로거 파라미터를 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/repository/PostRepository.java:63`<br>`java/board/src/main/java/com/example/board/repository/StatisticsDao.java:33`<br>`java/board/src/main/java/com/example/board/service/ReportService.java:121`<br>`java/board/src/main/java/com/example/board/support/CsvWriter.java:38`<br>`java/board/src/main/java/com/example/board/support/TextUtils.java:123`<br>`java/board/src/main/java/com/example/board/web/GlobalExceptionHandler.java:72`<br>`java/board/src/main/java/com/example/board/web/GlobalExceptionHandler.java:81`<br>`java/board/src/main/java/com/example/board/web/GlobalExceptionHandler.java:88` |
| STR-03 | append 인자 안에서 다시 문자열 연결 | StringBuilder 를 쓰면서 인자에서 + 로 임시 문자열을 만든다 | append 를 이어서 호출한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/support/TextUtils.java:123`<br>`java/board/src/main/java/com/example/board/web/GlobalExceptionHandler.java:72` |
| STR-04 | trim() 후 length() 로 빈 문자열 검사 | 검사만을 위해 새 문자열을 만든다 | isBlank() 등 전용 메서드를 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/MemberService.java:143`<br>`java/board/src/main/java/com/example/board/service/SearchService.java:52`<br>`java/board/src/main/java/com/example/board/support/TextUtils.java:35` |
| STR-05 | 비교를 위한 대소문자 변환 | toLowerCase().equals() 는 문자열을 새로 만들고 로케일 문제도 있다 | equalsIgnoreCase 를 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/CategoryService.java:39`<br>`java/board/src/main/java/com/example/board/service/SearchService.java:86`<br>`java/board/src/main/java/com/example/board/support/FileNames.java:44` |
| STR-06 | 비효율적인 빈 문자열 검사 | equals("") 나 length() 비교 대신 의도가 드러나는 방법이 있다 | isEmpty() 를 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/ContentPolicy.java:66`<br>`java/board/src/main/java/com/example/board/support/TextUtils.java:31`<br>`java/board/src/main/java/com/example/board/web/dto/MemberResponse.java:20` |
| STR-07 | 이어 붙인 리터럴 사이 공백 누락 | 줄을 나눠 이은 문자열에서 단어가 붙어 버린다 | 경계에 공백을 넣는다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/repository/PostRepository.java:63`<br>`java/board/src/main/java/com/example/board/repository/StatisticsDao.java:33`<br>`java/board/src/main/java/com/example/board/web/GlobalExceptionHandler.java:88` |
| STR-08 | 정규식이 아닌 인자로 replaceAll 사용 | 단순 치환에 정규식 엔진을 쓰고 특수문자 해석 위험이 있다 | replace 를 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/ContentPolicy.java:129`<br>`java/board/src/main/java/com/example/board/support/HtmlSanitizer.java:29` |
| STR-09 | 형식 문자열의 인자 부족 | 자리표시자보다 인자가 적어 실행 중 예외가 난다 | 자리표시자와 인자 수를 맞춘다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/domain/Member.java:120`<br>`java/board/src/main/java/com/example/board/service/MemberService.java:56`<br>`java/board/src/main/java/com/example/board/support/DateUtils.java:93` |
| STR-10 | 쓰이지 않는 형식 인자 | 넘긴 인자가 출력에 나오지 않아 의도와 다르다 | 자리표시자를 추가하거나 인자를 지운다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/domain/Member.java:96`<br>`java/board/src/main/java/com/example/board/service/PostService.java:135`<br>`java/board/src/main/java/com/example/board/support/DateUtils.java:35` |
| STR-11 | 문자열 안의 보이지 않는 제어 문자 | 눈에 보이지 않는 문자가 비교·출력을 망가뜨린다 | 이스케이프(\u200B 등)로 명시하거나 지운다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/ContentPolicy.java:32`<br>`java/board/src/main/java/com/example/board/support/TextUtils.java:17` |
| STR-12 | 잘못된 이스케이프 시퀀스 | 의미 없는 \ 이스케이프가 경고·버그가 된다 | raw 문자열이나 올바른 이스케이프를 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `python/board/boardapp/service/search.py:10`<br>`python/board/boardapp/support/file_names.py:7`<br>`python/board/boardapp/support/text.py:6`<br>`python/board/boardapp/support/text.py:50` |
| STR-13 | 문자열 포인터에 정수 더하기 | "abc" + n 은 연결이 아니라 포인터 이동이다 | 문자열 연결 함수를 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `cpp/board/src/search_service.cpp:123`<br>`cpp/board/src/text_utils.cpp:173` |

## NUM - 숫자와 래퍼 타입

| 코드 | smell | 왜 문제인가 | 개선 방향 | 언어 | BadCode 위치 |
|---|---|---|---|---|---|
| NUM-01 | BigDecimal(double) 생성자 | 이진 부동소수 오차가 그대로 들어간다 | BigDecimal.valueOf 나 문자열 생성자를 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/AttachmentService.java:88`<br>`java/board/src/main/java/com/example/board/service/ReportService.java:110` |
| NUM-02 | new Integer(...) 로 래퍼 생성 | 캐시를 쓰지 않고 매번 객체를 만든다(폐기 예정 API) | Integer.valueOf 나 기본형을 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/repository/StatisticsDao.java:144`<br>`java/board/src/main/java/com/example/board/service/SearchService.java:59` |
| NUM-03 | new Long(...) 으로 래퍼 생성 | 캐시를 쓰지 않고 매번 객체를 만든다(폐기 예정 API) | Long.valueOf 나 기본형을 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/repository/PostRepository.java:88`<br>`java/board/src/main/java/com/example/board/web/PostController.java:85` |
| NUM-04 | new Short(...) 로 래퍼 생성 | 캐시를 쓰지 않고 매번 객체를 만든다(폐기 예정 API) | Short.valueOf 나 기본형을 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/domain/Category.java:62`<br>`java/board/src/main/java/com/example/board/service/NotificationService.java:86` |
| NUM-05 | 불필요한 래퍼 객체 생성 | 기본형으로 충분한 곳에 래퍼 객체를 만든다 | 기본형이나 valueOf 를 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/domain/Category.java:62`<br>`java/board/src/main/java/com/example/board/domain/Member.java:25`<br>`java/board/src/main/java/com/example/board/repository/PostRepository.java:88`<br>`java/board/src/main/java/com/example/board/repository/StatisticsDao.java:144`<br>`java/board/src/main/java/com/example/board/service/ContentPolicy.java:56`<br>`java/board/src/main/java/com/example/board/service/NotificationService.java:86`<br>`java/board/src/main/java/com/example/board/service/SearchService.java:59`<br>`java/board/src/main/java/com/example/board/support/DateUtils.java:145`<br>`java/board/src/main/java/com/example/board/support/FileNames.java:37`<br>`java/board/src/main/java/com/example/board/support/PageQuery.java:41`<br>`java/board/src/main/java/com/example/board/web/MemberController.java:94`<br>`java/board/src/main/java/com/example/board/web/PostController.java:85` |
| NUM-06 | Boolean 래퍼 객체 생성 | 참/거짓 두 값뿐인데 객체를 새로 만든다 | boolean 기본형이나 Boolean.TRUE/FALSE 를 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/domain/Member.java:25`<br>`java/board/src/main/java/com/example/board/service/ContentPolicy.java:56`<br>`java/board/src/main/java/com/example/board/support/FileNames.java:37` |
| NUM-07 | 자료형 폭 이상의 시프트 | int 를 32 이상 시프트하면 의도와 다른 값이 나온다 | long 으로 계산하거나 시프트 거리를 바로잡는다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/support/IpAddressMatcher.java:47`<br>`java/board/src/main/java/com/example/board/support/PasswordHasher.java:60` |

## CTL - 제어 흐름

| 코드 | smell | 왜 문제인가 | 개선 방향 | 언어 | BadCode 위치 |
|---|---|---|---|---|---|
| CTL-01 | 흐름을 흐리는 break/continue | 반복문 중간 탈출이 흐름을 읽기 어렵게 만든다 | 조건을 반복 조건이나 메서드로 옮긴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/CommentService.java:66`<br>`java/board/src/main/java/com/example/board/service/CommentService.java:116`<br>`java/board/src/main/java/com/example/board/service/StatisticsService.java:95`<br>`java/board/src/main/java/com/example/board/support/TextUtils.java:135` |
| CTL-02 | 중괄호 없는 while | 본문 범위가 헷갈리고 수정 시 버그가 생긴다 | 항상 중괄호를 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/AuditService.java:71`<br>`java/board/src/main/java/com/example/board/service/ContentPolicy.java:99`<br>`java/board/src/main/java/com/example/board/support/KeywordHighlighter.java:43` |
| CTL-03 | default 없는 switch | 예상하지 못한 값이 조용히 무시된다 | default 를 두어 처리하거나 예외를 던진다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/domain/MemberRole.java:36`<br>`java/board/src/main/java/com/example/board/domain/NotificationType.java:15`<br>`java/board/src/main/java/com/example/board/service/NotificationService.java:81`<br>`java/board/src/main/java/com/example/board/service/NotificationService.java:217`<br>`java/board/src/main/java/com/example/board/web/AdminController.java:108`<br>`javascript/board/src/domain/post-status.js:20`<br>`javascript/board/src/service/notification-service.js:11`<br>`javascript/board/src/service/report-service.js:73`<br>`javascript/board/src/web/routes/admin.js:13`<br>`cpp/board/src/board_store.cpp:20`<br>`cpp/board/src/member_service.cpp:20` |
| CTL-04 | 실수형 반복 카운터 | 부동소수 오차로 반복 횟수가 달라진다 | 정수 카운터로 반복하고 값을 계산한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/NotificationService.java:197`<br>`java/board/src/main/java/com/example/board/support/DateUtils.java:105` |
| CTL-05 | 결과가 늘 같은 조건문 | 항상 참/거짓인 조건이 죽은 코드를 만든다 | 조건을 지우고 실제 흐름만 남긴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/AuditService.java:43`<br>`java/board/src/main/java/com/example/board/service/CommentService.java:76`<br>`java/board/src/main/java/com/example/board/support/TextUtils.java:143`<br>`java/board/src/main/java/com/example/board/web/GlobalExceptionHandler.java:50` |
| CTL-06 | 합칠 수 있는 중첩 if | 불필요한 중첩이 가독성을 떨어뜨린다 | 조건을 && 로 합친다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/PostService.java:118`<br>`java/board/src/main/java/com/example/board/service/ViewCountBuffer.java:107`<br>`java/board/src/main/java/com/example/board/support/FileNames.java:25`<br>`python/board/boardapp/service/comments.py:57`<br>`python/board/boardapp/service/posts.py:84` |
| CTL-07 | 헷갈리는 반복 변수 갱신 | 반복 변수를 증감부가 아닌 곳에서 바꾸거나 증감부에 부수효과를 넣어 흐름이 숨는다 | 반복 변수는 한 곳에서만 갱신한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/ReportService.java:79`<br>`java/board/src/main/java/com/example/board/support/CsvWriter.java:53`<br>`csharp/board/src/Board.Api/Support/CsvWriter.cs:48`<br>`csharp/board/src/Board.Api/Support/TextUtils.cs:86` |
| CTL-08 | 바뀌지 않는 반복 조건 | 조건 변수가 반복 안에서 바뀌지 않아 무한 루프나 죽은 코드가 된다 | 조건을 바꾸는 코드나 명시적 종료를 넣는다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/NotificationService.java:115`<br>`java/board/src/main/java/com/example/board/support/CsvWriter.java:123` |
| CTL-09 | 아무 효과 없는 continue | do-while(false) 안 continue 는 반복하지 않고 빠져나간다 | 의도한 분기를 if/return 으로 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/CommentService.java:66`<br>`java/board/src/main/java/com/example/board/support/TextUtils.java:135` |
| CTL-10 | 쓰이지 않는 레이블 | 참조되지 않는 레이블이 혼란만 준다 | 레이블을 지운다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/StatisticsService.java:81`<br>`java/board/src/main/java/com/example/board/support/CsvWriter.java:35` |
| CTL-11 | switch 안의 엉뚱한 레이블 | case 처럼 보이지만 레이블이라 분기되지 않는다 | case 로 고치거나 레이블을 지운다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `javascript/board/src/domain/post-status.js:45`<br>`javascript/board/src/service/statistics-service.js:18` |
| CTL-12 | 종료 조건과 증감 변수가 다른 for | 조건은 i 를 보는데 j 를 증가시켜 무한 루프가 된다 | 같은 변수를 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `javascript/board/src/service/post-service.js:24`<br>`javascript/board/src/support/text-utils.js:35` |
| CTL-13 | == / != 로 끝나는 for | 증감 폭에 따라 종료 값을 건너뛰어 끝나지 않는다 | < / <= 로 범위를 비교한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `javascript/board/src/repository/seed.js:44`<br>`javascript/board/src/support/paging.js:49` |
| CTL-14 | 방향이 거꾸로인 반복 카운터 | 조건과 반대 방향으로 증감해 끝나지 않는다 | 증감 방향을 조건에 맞춘다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `javascript/board/src/service/audit-service.js:32`<br>`javascript/board/src/support/date-utils.js:25` |
| CTL-15 | 중복된 분기 조건 | if/else if 나 case 에 같은 조건이 있어 뒤쪽 분기가 실행되지 않는다 | 조건을 바로잡거나 분기를 합친다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `javascript/board/src/service/content-policy.js:25`<br>`javascript/board/src/service/notification-service.js:35`<br>`javascript/board/src/support/paging.js:19`<br>`python/board/boardapp/service/notifications.py:13`<br>`python/board/boardapp/support/dates.py:22` |
| CTL-16 | 반복문이 아닌 곳의 레이블 | 블록이나 일반 문장에 레이블을 붙여 흐름을 헷갈리게 한다 | 레이블을 지우고 함수로 나눈다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `javascript/board/src/domain/post-status.js:45`<br>`javascript/board/src/service/comment-service.js:41`<br>`javascript/board/src/service/member-service.js:56`<br>`javascript/board/src/service/statistics-service.js:18` |
| CTL-18 | 반복문 밖의 break/continue | 반복문이 아닌 곳의 제어문은 오류이거나 의도와 다르다 | 반복문 안으로 옮기거나 return 으로 바꾼다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `python/board/scripts/export_members.py:38`<br>`python/board/scripts/purge_orphan_files.py:41` |
| CTL-19 | 빠져나갈 길이 없는 무한 루프 | while(true) 에 break 가 없어 영원히 돈다 | 종료 조건이나 break 를 둔다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `csharp/board/src/Board.Api/Services/NotificationDispatcher.cs:112`<br>`csharp/board/src/Board.Api/Services/ViewCountBuffer.cs:82` |
| CTL-20 | 반복 조건에서 매번 함수 호출 | 조건을 검사할 때마다 같은 값을 다시 계산한다 | 반복 전에 지역 변수에 담는다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `csharp/board/src/Board.Api/Services/SearchService.cs:53`<br>`csharp/board/src/Board.Api/Services/StatisticsService.cs:74`<br>`csharp/board/src/Board.Api/Support/CsvWriter.cs:21` |
| CTL-21 | 종료 조건 없는 for | for 에 종료 조건이 없어 흐름을 읽기 어렵다 | 종료 조건을 명시한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `csharp/board/src/Board.Api/Support/FileNames.cs:46`<br>`csharp/board/src/Board.Api/Support/TextUtils.cs:61` |
| CTL-22 | 조건이 비어 있는 반복문 | for(;;) 처럼 조건을 비워 의도가 숨는다 | 조건을 명시한 while 로 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `csharp/board/src/Board.Api/Support/FileNames.cs:46`<br>`csharp/board/src/Board.Api/Support/TextUtils.cs:61` |
| CTL-23 | break 없이 다음 case 로 넘어가는 switch | 의도치 않은 fall-through 로 다른 분기까지 실행된다 | 각 case 를 break/return 으로 끝낸다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `csharp/board/src/Board.Api/Domain/Member.cs:51`<br>`csharp/board/src/Board.Api/Domain/Post.cs:48`<br>`csharp/board/src/Board.Api/Services/NotificationService.cs:69` |

## BLK - 빈 코드와 불필요한 코드

| 코드 | smell | 왜 문제인가 | 개선 방향 | 언어 | BadCode 위치 |
|---|---|---|---|---|---|
| BLK-01 | 설명 없는 빈 메서드 | 의도적으로 비웠는지 구현을 빠뜨렸는지 알 수 없다 | 이유를 주석으로 남기거나 예외를 던진다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/config/WebConfig.java:29`<br>`java/board/src/main/java/com/example/board/service/LogNotificationSender.java:42`<br>`java/board/src/main/java/com/example/board/web/GlobalExceptionHandler.java:39` |
| BLK-02 | 빈 문장(;;) | 의미 없는 세미콜론이 코드에 남아 있다 | 지운다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/config/AppProperties.java:25`<br>`java/board/src/main/java/com/example/board/service/ReportService.java:117` |
| BLK-03 | 의미 없는 중괄호 블록 | 흐름 제어와 무관한 블록이 구조를 헷갈리게 한다 | 블록을 풀거나 메서드로 뽑는다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/domain/Post.java:115`<br>`java/board/src/main/java/com/example/board/service/CommentService.java:85` |
| BLK-04 | 빈 if 블록 | 조건만 있고 할 일이 없다 | 조건을 뒤집어 필요한 분기만 남긴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/PostService.java:84`<br>`java/board/src/main/java/com/example/board/support/FileNames.java:64`<br>`csharp/board/src/Board.Api/Services/PostService.cs:80`<br>`csharp/board/src/Board.Api/Support/FileNames.cs:35` |
| BLK-05 | 빈 인스턴스 초기화 블록 | 아무 일도 하지 않는 초기화 블록이다 | 지운다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/domain/Member.java:19`<br>`java/board/src/main/java/com/example/board/support/LruCache.java:22` |
| BLK-06 | 빈 static 블록 | 아무 일도 하지 않는 정적 초기화 블록이다 | 지운다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/support/HtmlSanitizer.java:14`<br>`java/board/src/main/java/com/example/board/support/TextUtils.java:21` |
| BLK-07 | 빈 switch | 분기가 하나도 없는 switch 다 | 지우거나 필요한 case 를 채운다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/domain/MemberRole.java:36`<br>`java/board/src/main/java/com/example/board/service/NotificationService.java:81`<br>`csharp/board/src/Board.Api/Services/NotificationService.cs:47`<br>`csharp/board/src/Board.Api/Web/AdminController.cs:81` |
| BLK-08 | 빈 반복문 | 본문 없는 반복은 의도를 숨기고 바쁜 대기가 되기도 한다 | 의도를 드러내는 코드로 바꾼다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/ContentPolicy.java:108`<br>`java/board/src/main/java/com/example/board/support/CsvWriter.java:105`<br>`csharp/board/src/Board.Api/Services/ViewCountBuffer.cs:41`<br>`csharp/board/src/Board.Api/Support/TextUtils.cs:25` |
| BLK-09 | 빈 블록 | 아무 일도 하지 않는 블록이 의도를 숨긴다 | 지우거나 필요한 처리를 넣는다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `javascript/board/src/service/attachment-service.js:84`<br>`javascript/board/src/service/comment-service.js:80`<br>`javascript/board/src/service/view-count-buffer.js:40`<br>`python/board/boardapp/service/attachments.py:76`<br>`python/board/boardapp/service/notifications.py:57`<br>`python/board/boardapp/support/ip_matcher.py:22` |
| BLK-10 | 도달할 수 없는 코드 | return/throw/break 뒤의 코드는 실행되지 않는다 | 지운다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `javascript/board/src/service/attachment-service.js:60`<br>`javascript/board/src/service/member-service.js:112`<br>`javascript/board/src/service/post-service.js:118` |
| BLK-11 | 쓰지 않는 대입 | 값을 넣고 쓰지 않아 실수나 남은 코드로 보인다 | 대입을 지우거나 실제로 사용한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `javascript/board/src/service/post-service.js:50`<br>`javascript/board/src/service/statistics-service.js:77`<br>`javascript/board/src/web/routes/comments.js:4` |
| BLK-12 | 쓰이지 않는 메서드 | 호출되지 않는 메서드가 유지보수 부담만 준다 | 지운다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `csharp/board/src/Board.Api/Services/PostService.cs:169`<br>`csharp/board/src/Board.Api/Support/TextUtils.cs:115` |
| BLK-13 | 쓰이지 않는 파라미터 | 받기만 하고 쓰지 않는 파라미터가 API 를 헷갈리게 한다 | 지우거나 사용한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `csharp/board/src/Board.Api/Services/AttachmentService.cs:193`<br>`csharp/board/src/Board.Api/Services/CommentService.cs:99` |
| BLK-14 | 쓰이지 않는 필드 | 값을 읽지 않는 필드가 남아 있다 | 지운다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `csharp/board/src/Board.Api/Services/AttachmentService.cs:15`<br>`csharp/board/src/Board.Api/Services/PostService.cs:12` |

## COL - 컬렉션과 배열

| 코드 | smell | 왜 문제인가 | 개선 방향 | 언어 | BadCode 위치 |
|---|---|---|---|---|---|
| COL-01 | toArray() 결과를 배열 타입으로 캐스팅 | Object[] 를 구체 배열로 캐스팅하면 실행 중 예외가 난다 | toArray(new T[0]) 을 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/ContentPolicy.java:87`<br>`java/board/src/main/java/com/example/board/service/SearchService.java:95`<br>`java/board/src/main/java/com/example/board/support/TextUtils.java:115` |
| COL-02 | 반복문으로 배열 복사 | 직접 복사는 느리고 실수하기 쉽다 | System.arraycopy·Arrays.copyOf 를 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/support/IpAddressMatcher.java:79`<br>`java/board/src/main/java/com/example/board/support/TextUtils.java:97` |
| COL-03 | 추상 컬렉션을 구체 타입으로 캐스팅 | 구현이 바뀌면 깨지고 추상화를 무너뜨린다 | 인터페이스 타입으로 다루거나 복사본을 만든다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/CommentService.java:101`<br>`java/board/src/main/java/com/example/board/service/StatisticsService.java:74`<br>`java/board/src/main/java/com/example/board/support/TextUtils.java:101` |
| COL-04 | 채우기만 하고 읽지 않는 컬렉션 | 쓸모없는 데이터가 메모리를 차지한다 | 컬렉션을 지우거나 실제로 사용한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/repository/StatisticsDao.java:96`<br>`java/board/src/main/java/com/example/board/service/AuditService.java:77`<br>`java/board/src/main/java/com/example/board/service/CommentService.java:105` |
| COL-05 | 읽기만 하고 채우지 않는 컬렉션 | 항상 비어 있어 조회 결과가 늘 없다 | 채우는 코드를 넣거나 컬렉션을 지운다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/repository/PostRepository.java:44`<br>`java/board/src/main/java/com/example/board/service/SearchService.java:82` |
| COL-06 | keySet 순회 후 get 조회 | 키마다 다시 조회해 두 번 찾는다 | entrySet 으로 순회한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/repository/StatisticsDao.java:73`<br>`java/board/src/main/java/com/example/board/service/StatisticsService.java:110` |
| COL-07 | 타입이 다른 키로 컬렉션 조회 | Long 키 맵을 Integer 로 조회하는 식이라 늘 실패한다 | 키 타입을 맞춘다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/repository/StatisticsDao.java:151`<br>`java/board/src/main/java/com/example/board/service/ViewCountBuffer.java:89` |
| COL-08 | 타입이 다른 원소로 컬렉션 수정 | remove/contains 에 다른 타입을 넘겨 아무 일도 일어나지 않는다 | 원소 타입을 맞춘다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/CommentService.java:124`<br>`java/board/src/main/java/com/example/board/service/SearchService.java:110` |
| COL-09 | Iterator 를 감싼 Iterable | 한 번만 순회할 수 있는 Iterable 이 만들어진다 | 매번 새 Iterator 를 만들거나 컬렉션을 노출한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/support/KeywordHighlighter.java:60`<br>`java/board/src/main/java/com/example/board/support/PageNumbers.java:46` |
| COL-10 | Iterable 을 겸하는 Iterator | iterator() 가 자기 자신을 돌려줘 두 번째 순회가 비어 있다 | Iterator 와 Iterable 을 분리한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/support/CsvWriter.java:136`<br>`java/board/src/main/java/com/example/board/support/PageNumbers.java:62` |
| COL-11 | 필터 없는 for…in | 상속된 속성까지 순회한다 | hasOwnProperty 로 거르거나 Object.keys 를 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `javascript/board/src/config/env.js:56`<br>`javascript/board/src/service/report-service.js:18` |
| COL-12 | 반복자 범위 계산 오류 | begin/end 를 잘못 짝지어 범위를 벗어난다 | 같은 컨테이너의 begin/end 를 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `cpp/board/src/post_service.cpp:156`<br>`cpp/board/src/search_service.cpp:73` |
| COL-13 | 반복자 비교 오류 | 서로 다른 컨테이너의 반복자를 비교한다 | 같은 컨테이너의 반복자끼리 비교한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `cpp/board/src/board_store.cpp:138`<br>`cpp/board/src/text_utils.cpp:55` |

## OOP - 클래스 설계

| 코드 | smell | 왜 문제인가 | 개선 방향 | 언어 | BadCode 위치 |
|---|---|---|---|---|---|
| OOP-01 | 상수 전용 인터페이스 | 상수를 쓰려고 인터페이스를 구현하면 공개 API 가 오염된다 | final 클래스의 상수나 enum 으로 옮기고 정적 참조한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/config/BoardDefaults.java:7`<br>`java/board/src/main/java/com/example/board/config/ErrorCodes.java:7`<br>`java/board/src/main/java/com/example/board/config/WebConfig.java:15`<br>`java/board/src/main/java/com/example/board/service/BoardException.java:11` |
| OOP-02 | 추상 메서드 없는 추상 클래스 | 왜 추상인지 알 수 없어 설계 의도가 흐리다 | 확장 지점을 추상 메서드로 만들거나 일반 클래스로 바꾼다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/domain/AbstractEntity.java:9`<br>`java/board/src/main/java/com/example/board/service/BoardException.java:11` |
| OOP-03 | equals/hashCode 를 한쪽만 재정의 | 해시 컬렉션에서 같은 객체를 찾지 못한다 | 둘을 함께 재정의한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/domain/Attachment.java:9`<br>`java/board/src/main/java/com/example/board/domain/Category.java:7` |
| OOP-04 | 생성자에서 static 필드 변경 | 인스턴스 생성이 전역 상태를 바꿔 예측하기 어렵다 | 정적 상태는 정적 팩토리나 별도 컴포넌트에서 관리한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/NotificationService.java:58`<br>`java/board/src/main/java/com/example/board/support/CsvWriter.java:28` |
| OOP-05 | static 이 아닌 상수 필드 | 인스턴스마다 같은 상수를 들고 있다 | static final 로 선언한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/config/SchedulingConfig.java:19`<br>`java/board/src/main/java/com/example/board/service/ContentPolicy.java:25`<br>`java/board/src/main/java/com/example/board/service/SearchService.java:32` |
| OOP-06 | 흩어진 필드 선언 위치 | 메서드 사이에 필드가 있어 클래스 구조를 파악하기 어렵다 | 필드를 클래스 앞부분에 모은다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/domain/Comment.java:84`<br>`java/board/src/main/java/com/example/board/support/CsvWriter.java:79`<br>`java/board/src/main/java/com/example/board/support/LruCache.java:44` |
| OOP-07 | 상위 클래스와 같은 이름의 클래스 | 패키지만 다른 같은 이름이 혼란을 준다 | 역할이 드러나는 다른 이름을 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/AttachmentService.java:226`<br>`java/board/src/main/java/com/example/board/support/CountingOutputStream.java:31` |
| OOP-08 | 대소문자만 다른 메서드 이름 | getViewcount/getViewCount 처럼 헷갈려 잘못 호출한다 | 이름을 하나로 정리한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/domain/Post.java:79`<br>`java/board/src/main/java/com/example/board/support/TextUtils.java:39` |
| OOP-09 | 헷갈리는 오버로드 | 박싱 타입만 다른 오버로드는 호출 대상이 정적 타입에 따라 갈린다 | 메서드 이름을 다르게 짓는다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/PostService.java:170`<br>`java/board/src/main/java/com/example/board/support/TextUtils.java:85` |
| OOP-10 | static 이어도 되는 내부 클래스 | 바깥 인스턴스 참조를 불필요하게 붙들어 메모리 누수 위험이 있다 | static 중첩 클래스로 바꾼다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/NotificationService.java:233`<br>`java/board/src/main/java/com/example/board/support/RequestRateLimiter.java:63` |
| OOP-11 | 구현할 수 없는 인터페이스 | 접근 불가 메서드 때문에 다른 패키지에서 구현할 수 없다 | 메서드 시그니처를 공개 타입으로 바꾼다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/domain/AbstractEntity.java:55`<br>`java/board/src/main/java/com/example/board/support/TextUtils.java:181` |
| OOP-12 | 상속 메서드와 바깥 메서드의 미묘한 호출 | 내부 클래스에서 같은 이름의 상속 메서드가 바깥 메서드를 가린다 | this./Outer.this. 로 명시하거나 이름을 바꾼다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/support/CsvWriter.java:171`<br>`java/board/src/main/java/com/example/board/support/LruCache.java:102` |
| OOP-13 | record 에서 무시되는 직렬화 멤버 | record 는 writeObject 등을 쓰지 않아 의도한 직렬화가 안 된다 | 직렬화 커스터마이징 멤버를 지우거나 일반 클래스로 바꾼다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/domain/Notification.java:21`<br>`java/board/src/main/java/com/example/board/service/SearchHit.java:18` |
| OOP-14 | 내장 객체 재정의 | 전역 내장 객체를 덮어써 다른 코드가 깨진다 | 다른 이름을 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `javascript/board/src/config/env.js:18`<br>`javascript/board/src/support/csv-writer.js:4` |
| OOP-15 | 결과를 버리는 new | 생성한 객체를 쓰지 않아 부작용에 기대는 코드가 된다 | 결과를 변수에 담거나 함수 호출로 바꾼다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `javascript/board/src/service/content-policy.js:67`<br>`javascript/board/src/service/notification-service.js:114` |
| OOP-16 | 클래스와 같은 이름의 필드 | 필드 이름이 클래스 이름과 같아 헷갈린다 | 역할이 드러나는 이름으로 바꾼다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `python/board/boardapp/service/notifications.py:36`<br>`python/board/boardapp/service/notifications.py:48`<br>`python/board/boardapp/support/passwords.py:15`<br>`python/board/boardapp/support/passwords.py:26` |
| OOP-17 | 만들고 쓰지 않는 객체·구조체 | 이름 없이 만들거나 선언만 하고 쓰지 않아 의도가 불분명하다 | 변수에 담아 쓰거나 지운다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `cpp/board/src/notification_service.cpp:58`<br>`cpp/board/src/post_service.cpp:82`<br>`c99/board/src/post.c:302`<br>`c99/board/src/search.c:131` |
| OOP-18 | 초기화하지 않은 멤버 | 구조체/클래스 멤버에 쓰레기 값이 남는다 | 선언 시나 생성 시 초기화한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `cpp/board/src/board_store.cpp:171`<br>`cpp/board/src/post_service.cpp:169`<br>`c99/board/cli/board_cli.c:135`<br>`c99/board/src/report.c:250` |

## STY - 가독성

| 코드 | smell | 왜 문제인가 | 개선 방향 | 언어 | BadCode 위치 |
|---|---|---|---|---|---|
| STY-01 | 메서드 파라미터 재할당 | 입력값이 중간에 바뀌어 흐름을 따라가기 어렵다 | 새 지역 변수에 담는다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/PostService.java:102`<br>`java/board/src/main/java/com/example/board/service/SearchService.java:50`<br>`java/board/src/main/java/com/example/board/support/TextUtils.java:66` |
| STY-02 | 단항 연산자 반복 | !!x, - -x 처럼 읽기 어렵고 실수처럼 보인다 | 한 번만 쓰거나 식을 단순화한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/domain/Post.java:102`<br>`java/board/src/main/java/com/example/board/service/ContentPolicy.java:70` |
| STY-03 | 오해를 부르는 들여쓰기 | 중괄호 없는 본문 다음 줄이 같은 블록처럼 보인다 | 중괄호를 쓰고 들여쓰기를 바로잡는다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/AuditService.java:48`<br>`java/board/src/main/java/com/example/board/support/DateUtils.java:80`<br>`java/board/src/main/java/com/example/board/web/PostController.java:123` |
| STY-04 | 연산자 우선순위와 반대인 공백 | a+b * c 처럼 써서 계산 순서를 잘못 읽게 한다 | 괄호를 쓰고 공백을 우선순위에 맞춘다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/config/AppProperties.java:99`<br>`java/board/src/main/java/com/example/board/support/PageNumbers.java:17`<br>`java/board/src/main/java/com/example/board/support/PasswordHasher.java:50` |
| STY-05 | 필드와 헷갈리는 지역 변수 | 필드와 같은 이름의 지역 변수가 필드를 가린다 | 이름을 바꾸거나 this 로 명시한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/PostService.java:189`<br>`java/board/src/main/java/com/example/board/service/SearchService.java:68` |
| STY-06 | 자기 자신에게 대입 | x = x 는 아무 효과가 없다 | 지우거나 의도한 대입으로 고친다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `javascript/board/src/service/category-service.js:70`<br>`javascript/board/src/support/paging.js:42`<br>`python/board/boardapp/service/members.py:74`<br>`python/board/boardapp/web/board_api.py:31` |
| STY-07 | 논리 연산 자리의 비트 연산자 | & / | 는 단락 평가를 하지 않고 의도와 다르다 | && / || 를 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `javascript/board/src/service/member-service.js:119`<br>`javascript/board/src/service/statistics-service.js:42`<br>`javascript/board/src/support/ip-matcher.js:27`<br>`javascript/board/src/support/ip-matcher.js:30` |
| STY-08 | 예약어를 이름으로 사용 | 예약어나 미래 예약어를 식별자로 써 혼란을 준다 | 다른 이름을 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `javascript/board/src/domain/post.js:4`<br>`javascript/board/src/service/statistics-service.js:30`<br>`javascript/board/src/web/routes/health.js:5` |
| STY-09 | 불필요한 괄호 | 의미 없는 괄호가 식을 읽기 어렵게 한다 | 괄호를 지운다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `javascript/board/src/service/post-service.js:70`<br>`javascript/board/src/service/search-service.js:59`<br>`javascript/board/src/support/date-utils.js:16`<br>`javascript/board/src/support/paging.js:37`<br>`javascript/board/src/support/text-utils.js:23`<br>`python/board/boardapp/service/search.py:21`<br>`python/board/boardapp/support/paging.py:45` |
| STY-10 | 양쪽이 같은 이항 연산 | a == a, a - a 처럼 결과가 뻔하거나 오타다 | 의도한 피연산자로 고친다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `javascript/board/src/service/category-service.js:20`<br>`javascript/board/src/service/post-service.js:11`<br>`python/board/boardapp/service/content_policy.py:26`<br>`python/board/boardapp/service/posts.py:22` |
| STY-11 | undefined 를 변수 이름으로 사용 | undefined 를 가려 비교 결과가 달라진다 | 다른 이름을 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `javascript/board/src/support/text-utils.js:5`<br>`javascript/board/src/web/http-helpers.js:16` |
| STY-12 | 옛 비교 연산자 <> | 사라진 문법이라 읽는 사람이 헷갈린다 | != 를 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `python/board/boardapp/repository/statistics_dao.py:44`<br>`python/board/boardapp/service/statistics.py:14`<br>`python/board/boardapp/service/statistics.py:38` |
| STY-13 | 한 줄에 여러 문장 | 세미콜론으로 이어 써 읽고 디버깅하기 어렵다 | 한 줄에 한 문장을 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `python/board/boardapp/support/paging.py:52`<br>`python/board/boardapp/web/comments_api.py:30` |
| STY-14 | ++ / -- 처럼 보이는 연산 | 파이썬에서 ++x 는 증가가 아니라 부호 두 번이다 | x += 1 을 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `python/board/boardapp/service/notifications.py:76`<br>`python/board/boardapp/service/reports.py:45` |

## TYP - 타입 비교와 검사

| 코드 | smell | 왜 문제인가 | 개선 방향 | 언어 | BadCode 위치 |
|---|---|---|---|---|---|
| TYP-01 | 객체를 == 로 비교 | 값이 아니라 참조를 비교해 같은 값도 다르다고 나온다 | equals 나 Objects.equals 를 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/domain/Category.java:80`<br>`java/board/src/main/java/com/example/board/service/CategoryService.java:52`<br>`java/board/src/main/java/com/example/board/service/SearchService.java:86` |
| TYP-02 | 결과가 뻔한 instanceof | 항상 참인 타입 검사는 불필요하다 | 검사를 지운다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/NotificationService.java:184`<br>`java/board/src/main/java/com/example/board/web/GlobalExceptionHandler.java:46` |
| TYP-03 | 서로 모순되는 타입 검사 | 앞의 검사 때문에 뒤의 분기가 절대 실행되지 않는다 | 검사 순서를 바로잡는다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/NotificationService.java:207`<br>`java/board/src/main/java/com/example/board/web/GlobalExceptionHandler.java:58` |
| TYP-04 | 비교할 수 없는 타입끼리 equals | 타입이 달라 항상 false 다 | 같은 타입의 값을 비교한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/domain/Post.java:127`<br>`java/board/src/main/java/com/example/board/service/PostService.java:151`<br>`java/board/src/main/java/com/example/board/service/ViewCountBuffer.java:54` |
| TYP-05 | NaN 과 직접 비교 | NaN 은 자기 자신과도 같지 않아 비교가 늘 거짓이다 | Number.isNaN 을 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `javascript/board/src/support/paging.js:6`<br>`javascript/board/src/web/http-helpers.js:8` |
| TYP-06 | 숫자 자리에 bool 전달 | true/false 가 1/0 으로 바뀌어 의도와 다르게 동작한다 | 의도한 숫자를 넘긴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `cpp/board/src/attachment_store.cpp:96`<br>`cpp/board/src/member_service.cpp:125`<br>`c99/board/src/attachment.c:274`<br>`c99/board/src/search.c:38` |
| TYP-07 | bool 포인터에 true/false 대입 | *p 가 아니라 포인터 자체에 값을 넣는다 | *p = true 로 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `cpp/board/src/legacy/legacy_console.cpp:70`<br>`cpp/board/src/legacy/legacy_console.cpp:126` |

## API - API 사용

| 코드 | smell | 왜 문제인가 | 개선 방향 | 언어 | BadCode 위치 |
|---|---|---|---|---|---|
| API-01 | 표준 출력·콘솔 직접 사용 | System.out, console.log 같은 직접 출력은 로그 수준·포맷·저장 위치를 제어할 수 없다 | 로거를 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/BoardApplication.java:17`<br>`java/board/src/main/java/com/example/board/repository/StatisticsDao.java:61`<br>`java/board/src/main/java/com/example/board/service/ReportService.java:153`<br>`javascript/board/src/server.js:20`<br>`javascript/board/src/service/attachment-service.js:35`<br>`javascript/board/src/service/member-service.js:66` |
| API-02 | ResultSet.next() 결과 미확인 | 행이 없을 때 예외가 나거나 잘못된 값을 읽는다 | next() 결과를 확인한 뒤 읽는다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/repository/StatisticsDao.java:123`<br>`java/board/src/main/java/com/example/board/repository/StatisticsDao.java:161` |
| API-03 | skip() 의 인자·반환값 미확인 | 음수 인자나 실제로 건너뛴 양을 확인하지 않아 위치가 어긋난다 | 인자를 검증하고 반환값을 확인한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/AttachmentService.java:129`<br>`java/board/src/main/java/com/example/board/service/AttachmentService.java:152` |
| API-04 | arguments.callee / caller 사용 | 폐기된 기능이며 strict 모드에서 오류가 난다 | 함수 이름을 직접 참조한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `javascript/board/src/service/audit-service.js:5`<br>`javascript/board/src/service/notification-service.js:62` |
| API-05 | indexOf 결과를 0 초과로 비교 | 맨 앞(0)에서 찾은 경우를 놓친다 | >= 0 이나 includes 를 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `javascript/board/src/service/search-service.js:13`<br>`javascript/board/src/support/file-names.js:20`<br>`javascript/board/src/support/html-sanitizer.js:26` |
| API-06 | GC 직접 호출 | 가비지 컬렉션을 강제로 돌리면 성능만 나빠진다 | 런타임에 맡긴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `csharp/board/src/Board.Api/Services/StatisticsService.cs:47`<br>`csharp/board/src/Board.Api/Web/AdminController.cs:178` |
| API-07 | popen 인자 실수 | 모드 인자를 잘못 줘 파이프가 열리지 않거나 오동작한다 | "r"/"w" 를 올바르게 준다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `cpp/board/src/audit_log.cpp:243`<br>`cpp/board/src/notification_service.cpp:133`<br>`c99/board/src/audit.c:176`<br>`c99/board/src/notify.c:124` |
| API-08 | 같은 버퍼를 원본과 대상으로 쓰는 sprintf | 겹치는 메모리를 읽고 쓰면 결과가 정의되지 않는다 | 별도 버퍼에 만든 뒤 복사한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `cpp/board/src/attachment_store.cpp:84`<br>`cpp/board/src/audit_log.cpp:258`<br>`c99/board/src/attachment.c:215`<br>`c99/board/src/report.c:271` |
| API-09 | 표준 C 함수의 인자 실수 | memset 인자 순서 등 흔한 실수로 의도와 다르게 동작한다 | 시그니처에 맞게 인자를 준다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `cpp/board/src/member_service.cpp:99`<br>`cpp/board/src/text_utils.cpp:161`<br>`c99/board/src/paging.c:66`<br>`c99/board/src/report.c:170` |
| API-10 | 스트림에 스트림 객체를 출력 | cout << cout 처럼 써서 주소가 찍힌다 | 출력할 값을 넘긴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `cpp/board/src/legacy/legacy_console.cpp:103`<br>`cpp/board/src/legacy/legacy_console.cpp:109` |
| API-11 | 쓰기 전용으로 연 파일 읽기 | 열기 모드와 다른 동작이라 실패한다 | 모드를 맞춰 연다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `cpp/board/src/attachment_store.cpp:102`<br>`cpp/board/src/audit_log.cpp:201`<br>`c99/board/src/attachment.c:243`<br>`c99/board/src/store.c:167` |
| API-12 | 읽기/쓰기 전환 시 위치 지정 누락 | 같은 파일에서 읽기와 쓰기를 바꿀 때 fseek 없이 하면 정의되지 않는다 | 전환 전에 fseek/fflush 를 호출한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `cpp/board/src/attachment_store.cpp:119`<br>`cpp/board/src/audit_log.cpp:217`<br>`c99/board/src/audit.c:161`<br>`c99/board/src/report.c:265` |
| API-13 | 읽기 전용으로 연 파일에 쓰기 | 열기 모드와 다른 동작이라 실패한다 | 모드를 맞춰 연다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `cpp/board/src/attachment_store.cpp:132`<br>`cpp/board/src/audit_log.cpp:233`<br>`c99/board/src/notify.c:108`<br>`c99/board/src/store.c:150` |

## SEC - 하드코딩

| 코드 | smell | 왜 문제인가 | 개선 방향 | 언어 | BadCode 위치 |
|---|---|---|---|---|---|
| SEC-01 | IP 주소 하드코딩 | 환경이 바뀔 때마다 코드를 고쳐야 하고 노출 위험이 있다 | 설정 파일로 옮긴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/config/AppProperties.java:175`<br>`java/board/src/main/java/com/example/board/support/ClientIpResolver.java:24`<br>`java/board/src/main/java/com/example/board/web/AdminIpInterceptor.java:39` |
| SEC-02 | 주민등록번호 하드코딩 | 개인정보가 소스에 그대로 노출된다 | 설정·보안 저장소로 옮기고 테스트에는 가짜 값을 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `csharp/board/src/Board.Api/Data/DemoDataSeeder.cs:13`<br>`csharp/board/src/Board.Api/Services/MemberService.cs:118` |

## DOC - 문서 주석

| 코드 | smell | 왜 문제인가 | 개선 방향 | 언어 | BadCode 위치 |
|---|---|---|---|---|---|
| DOC-01 | 던질 수 없는 예외를 적은 @throws | 문서가 실제 동작과 달라 호출자를 오도한다 | 실제로 던지는 예외만 적는다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/ReportService.java:99`<br>`java/board/src/main/java/com/example/board/support/CsvWriter.java:96`<br>`java/board/src/main/java/com/example/board/web/AttachmentController.java:75` |
| DOC-02 | 존재하지 않는 @param | 없는 파라미터를 설명해 문서가 틀렸다 | 실제 파라미터에 맞춘다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/main/java/com/example/board/service/MemberService.java:46`<br>`java/board/src/main/java/com/example/board/service/StatisticsService.java:62`<br>`java/board/src/main/java/com/example/board/web/dto/PostResponse.java:18` |
| DOC-03 | 남겨 둔 FIXME | 고칠 일을 표시만 하고 방치했다 | 고치고 표시를 지우거나 이슈로 옮긴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `python/board/boardapp/service/attachments.py:42`<br>`python/board/boardapp/support/passwords.py:7`<br>`python/board/boardapp/web/admin_api.py:23` |
| DOC-04 | docstring 없는 공개 함수·클래스 | 무엇을 하는지 문서가 없다 | docstring 을 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `python/board/boardapp/errors.py:60`<br>`python/board/boardapp/repository/comments.py:46`<br>`python/board/boardapp/support/text.py:55`<br>`python/board/tests/test_paging.py:19` |
| DOC-05 | 주석으로 막아 둔 코드 | 죽은 코드가 주석으로 남아 혼란을 준다 | 지운다(이력은 버전 관리에 있다) | Java, JavaScript, Python, C#, C++, C (C99), SQL | `python/board/boardapp/repository/posts.py:33`<br>`python/board/boardapp/service/search.py:64` |

## TST - 테스트 코드

| 코드 | smell | 왜 문제인가 | 개선 방향 | 언어 | BadCode 위치 |
|---|---|---|---|---|---|
| TST-01 | @Nested 가 빠진 내부 테스트 클래스 | JUnit 5 가 내부 클래스 테스트를 실행하지 않는다 | @Nested 를 붙인다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/test/java/com/example/board/service/PostServiceTest.java:74`<br>`java/board/src/test/java/com/example/board/support/TextUtilsTest.java:23`<br>`java/board/src/test/java/com/example/board/support/TextUtilsTest.java:43` |
| TST-02 | 모든 public 메서드를 mock 처리한 테스트 | 하나의 테스트가 너무 많은 것을 검증하거나 실제 객체가 더 적합하다 | 필요한 메서드만 stub 하거나 실제 객체를 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `java/board/src/test/java/com/example/board/service/LegacyNotificationServiceTest.java:28`<br>`java/board/src/test/java/com/example/board/service/LegacyReportServiceTest.java:25` |

## FUN - 함수

| 코드 | smell | 왜 문제인가 | 개선 방향 | 언어 | BadCode 위치 |
|---|---|---|---|---|---|
| FUN-01 | 같은 이름의 매개변수 | 뒤의 매개변수가 앞의 것을 가려 값이 사라진다 | 이름을 다르게 짓는다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `javascript/board/src/server.js:23`<br>`javascript/board/src/service/notification-service.js:44` |
| FUN-02 | 반복문 안의 함수 선언 | 반복마다 함수가 새로 만들어지고 클로저 버그가 생기기 쉽다 | 함수를 반복문 밖에 선언한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `javascript/board/src/service/report-service.js:44`<br>`javascript/board/src/service/search-service.js:45` |
| FUN-03 | 값을 돌려주는 setter | setter 의 반환값은 버려져 의미가 없다 | 반환하지 않는다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `javascript/board/src/domain/member.js:44`<br>`javascript/board/src/domain/post.js:34` |
| FUN-04 | 매개변수가 너무 많은 함수 | 호출부가 읽기 어렵고 순서 실수가 생긴다 | 객체로 묶거나 함수를 나눈다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `python/board/boardapp/repository/posts.py:48`<br>`python/board/boardapp/service/audit.py:28`<br>`python/board/boardapp/service/reports.py:30` |
| FUN-05 | return 이 너무 많은 함수 | 출구가 많아 흐름을 따라가기 어렵다 | 조건을 정리해 출구를 줄인다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `python/board/boardapp/service/content_policy.py:44`<br>`python/board/boardapp/support/file_names.py:44` |

## MEM - 메모리

| 코드 | smell | 왜 문제인가 | 개선 방향 | 언어 | BadCode 위치 |
|---|---|---|---|---|---|
| MEM-01 | 자료형 크기의 배수가 아닌 할당 | malloc 크기가 요소 크기와 맞지 않아 버퍼가 넘친다 | n * sizeof(T) 로 할당한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `cpp/board/src/attachment_store.cpp:177`<br>`cpp/board/src/audit_log.cpp:159` |
| MEM-02 | 할당과 해제 함수의 짝 불일치 | new[] 를 delete 로, malloc 을 delete 로 해제한다 | 짝에 맞는 해제 함수를 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `cpp/board/src/attachment_store.cpp:166`<br>`cpp/board/src/audit_log.cpp:43` |
| MEM-03 | std::string 멤버가 있는 객체에 memset | 내부 포인터가 지워져 파괴된다 | 생성자/대입으로 초기화한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `cpp/board/src/post_service.cpp:146`<br>`cpp/board/src/statistics.cpp:35` |
| MEM-04 | 생성자가 있는 클래스를 malloc 으로 할당 | 생성자가 호출되지 않는다 | new 나 make_unique 를 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `cpp/board/src/notification_service.cpp:153`<br>`cpp/board/src/post_service.cpp:121` |
| MEM-05 | strdup 등 결과를 해제하지 않음 | 문자열 함수가 할당한 메모리가 누수된다 | 다 쓴 뒤 free 한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `cpp/board/src/member_service.cpp:108`<br>`cpp/board/src/statistics.cpp:102`<br>`c99/board/src/member.c:130`<br>`c99/board/src/post.c:60` |
| MEM-06 | auto_ptr 에 배열 | auto_ptr 은 delete 로 해제해 배열이 잘못 해제된다 | std::vector 나 unique_ptr<T[]> 를 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `cpp/board/src/attachment_store.cpp:143`<br>`cpp/board/src/audit_log.cpp:147` |
| MEM-07 | auto_ptr 을 담는 컨테이너 | 복사 시 소유권이 옮겨져 컨테이너가 망가진다 | unique_ptr/shared_ptr 를 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `cpp/board/include/board/notification_service.h:55`<br>`cpp/board/src/search_service.cpp:85` |
| MEM-08 | 지역 변수 주소 반환 | 함수가 끝나면 사라지는 스택 주소를 돌려준다 | 호출자 버퍼나 동적 할당을 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `c99/board/src/comment.c:159`<br>`c99/board/src/report.c:205` |
| MEM-09 | 해제하지 않은 동적 메모리 | malloc 한 메모리를 경로에 따라 free 하지 않는다 | 모든 경로에서 해제한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `c99/board/src/notify.c:41`<br>`c99/board/src/search.c:134` |
| MEM-10 | 크기를 명시하지 않은 배열 선언 | 초기값에 따라 크기가 바뀌어 경계 계산이 틀리기 쉽다 | 크기를 상수로 명시한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `c99/board/include/board/attachment.h:16`<br>`c99/board/include/board/category.h:9`<br>`c99/board/include/board/text.h:11` |
| MEM-11 | 크기를 숫자로 직접 씀 | 자료형 크기를 4, 8 처럼 하드코딩해 플랫폼마다 틀린다 | sizeof 를 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `c99/board/src/report.c:66`<br>`c99/board/src/search.c:136` |

## VAR - 가변 인자

| 코드 | smell | 왜 문제인가 | 개선 방향 | 언어 | BadCode 위치 |
|---|---|---|---|---|---|
| VAR-01 | va_end 누락 | va_start 로 연 가변 인자 목록을 정리하지 않는다 | 모든 경로에서 va_end 를 호출한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `cpp/board/src/log_format.cpp:150`<br>`cpp/board/src/notification_service.cpp:146`<br>`c99/board/src/audit.c:99`<br>`c99/board/src/notify.c:94` |
| VAR-02 | va_start 누락 | 초기화하지 않은 va_list 를 쓴다 | va_arg 전에 va_start 를 호출한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `cpp/board/src/audit_log.cpp:118`<br>`cpp/board/src/log_format.cpp:130`<br>`c99/board/cli/board_cli.c:41`<br>`c99/board/src/report.c:213` |
| VAR-03 | va_start 중복 호출 | va_end 없이 다시 va_start 하면 정의되지 않는다 | va_end 후 다시 시작하거나 va_copy 를 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `cpp/board/src/log_format.cpp:120`<br>`cpp/board/src/notification_service.cpp:50`<br>`c99/board/src/attachment.c:199`<br>`c99/board/src/audit.c:109` |
| VAR-04 | 참조 매개변수로 va_start | va_start 의 기준 인자가 참조면 정의되지 않는다 | 값 매개변수를 기준으로 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `cpp/board/src/audit_log.cpp:51`<br>`cpp/board/src/log_format.cpp:65`<br>`c99/board/src/comment.c:19`<br>`c99/board/src/text.c:240` |

## PRE - 전처리기

| 코드 | smell | 왜 문제인가 | 개선 방향 | 언어 | BadCode 위치 |
|---|---|---|---|---|---|
| PRE-01 | #include 앞의 다른 코드 | include 전에 선언이나 코드가 있어 의존 순서가 숨는다 | include 를 파일 맨 앞(주석·전처리 다음)에 둔다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `cpp/board/src/post_service.cpp:17`<br>`cpp/board/src/text_utils.cpp:13`<br>`c99/board/include/board/report.h:9`<br>`c99/board/src/notify.c:116` |
| PRE-02 | # 과 지시어 사이 공백 | # define 처럼 써서 일관성이 깨진다 | #define 으로 붙여 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `cpp/board/include/board/platform.h:10`<br>`cpp/board/include/board/platform.h:14`<br>`cpp/board/src/legacy/legacy_console.cpp:26` |
| PRE-03 | defined 를 정해진 형태가 아니게 사용 | 매크로 확장으로 defined 를 만들면 정의되지 않는다 | defined(X) / defined X 로만 쓴다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `cpp/board/include/board/platform.h:18`<br>`cpp/board/src/legacy/legacy_console.cpp:15`<br>`cpp/board/src/legacy/legacy_console.cpp:24`<br>`c99/board/include/board/board.h:45`<br>`c99/board/src/audit.c:15`<br>`c99/board/src/text.c:205` |
| PRE-04 | 전처리 지시어처럼 보이는 매크로 인수 | #define 같은 토큰을 매크로 인수로 넘기면 정의되지 않는다 | 인수에 지시어 모양 토큰을 쓰지 않는다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `c99/board/cli/board_cli.c:91`<br>`c99/board/include/board/board.h:40`<br>`c99/board/include/board/report.h:12` |

## SQL - SQL

| 코드 | smell | 왜 문제인가 | 개선 방향 | 언어 | BadCode 위치 |
|---|---|---|---|---|---|
| SQL-01 | INSERT 의 컬럼 수와 값 수 불일치 | 개수가 맞지 않아 실패하거나 엉뚱한 컬럼에 들어간다 | 컬럼과 값을 하나씩 맞춘다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `sql/board/maintenance/legacy/2025_08_category_tip_merge.sql:5`<br>`sql/board/maintenance/legacy/2025_11_legacy_member_import.sql:6` |
| SQL-02 | 중복된 별칭 | 같은 별칭을 두 번 써 어느 테이블인지 모호하다 | 별칭을 고유하게 짓는다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `sql/board/maintenance/legacy/2025_08_category_tip_merge.sql:16`<br>`sql/board/maintenance/legacy/2025_11_legacy_member_import.sql:14`<br>`sql/board/maintenance/legacy/2025_11_legacy_member_import.sql:22` |
| SQL-03 | 별칭 없는 조인 컬럼 | 어느 테이블 컬럼인지 모호해 스키마가 바뀌면 깨진다 | 모든 컬럼에 별칭을 붙인다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `sql/board/sql/03_views.sql:5`<br>`sql/board/sql/11_post_queries.sql:21`<br>`sql/board/sql/30_admin_reports.sql:5` |
| SQL-04 | WHERE 없는 UPDATE/DELETE | 테이블 전체가 바뀌거나 지워진다 | WHERE 조건을 반드시 둔다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `sql/board/sql/20_nightly_batch.sql:8`<br>`sql/board/sql/21_statistics_batch.sql:7`<br>`sql/board/sql/21_statistics_batch.sql:18` |
| SQL-05 | 컬럼 목록 없는 INSERT | 테이블 구조가 바뀌면 값이 엉뚱한 컬럼에 들어간다 | 컬럼 이름을 명시한다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `sql/board/sql/02_seed.sql:5`<br>`sql/board/sql/20_nightly_batch.sql:40`<br>`sql/board/sql/21_statistics_batch.sql:10` |
| SQL-06 | SELECT * | 필요 없는 컬럼까지 읽고 구조 변경에 약하다 | 필요한 컬럼만 적는다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `sql/board/sql/10_member_queries.sql:5`<br>`sql/board/sql/11_post_queries.sql:30`<br>`sql/board/sql/30_admin_reports.sql:23` |
| SQL-07 | 별칭 없는 서브쿼리 | 서브쿼리 결과를 가리킬 이름이 없다 | 서브쿼리에 별칭을 붙인다 | Java, JavaScript, Python, C#, C++, C (C99), SQL | `sql/board/sql/11_post_queries.sql:37`<br>`sql/board/sql/12_search_queries.sql:28`<br>`sql/board/sql/30_admin_reports.sql:13` |
