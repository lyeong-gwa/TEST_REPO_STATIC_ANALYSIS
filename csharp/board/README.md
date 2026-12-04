# Board (C# / .NET 8)

게시판 서비스의 C# 구현. Java 판(`java/board`)과 같은 도메인(회원, 게시글, 댓글, 카테고리, 첨부파일, 검색,
알림, 감사 로그, 통계, 관리자)을 ASP.NET Core 컨트롤러 API + SQLite 로 구현했다.

- `src/Board.Api`     ASP.NET Core 8 Web API (Microsoft.Data.Sqlite, 레거시 리포트 연동용 Microsoft.Data.SqlClient)
- `tests/Board.Tests` xUnit 테스트 (단위 + WebApplicationFactory 통합 테스트)

```
dotnet test Board.sln          # 빌드 + 테스트
dotnet run --project src/Board.Api
```

인증은 단순화되어 있다: 로그인 응답의 회원 ID 를 `X-Member-Id` 헤더로 보낸다.
관리자 API(`/api/admin/**`)는 `Board:AdminAllowedIps` 에 등록된 IP 에서만 호출할 수 있다.
푸시 게이트웨이, 메일, 레거시 리포트 DB 연동은 기본값이 꺼져 있다(`appsettings.json`).
