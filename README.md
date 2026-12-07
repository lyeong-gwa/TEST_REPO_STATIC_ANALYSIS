# TEST_REPO_STATIC_ANALYSIS

코드 정적분석과 **code smell** 을 개인적으로 공부하기 위한 저장소입니다.
같은 게시판 서비스를 여러 언어(Java, JavaScript, Python, C#, C++, C, SQL, TypeScript, Kotlin)로 만들어, 일부러 smell 을 넣은 버전(BadCode)과 그것을 한 건씩 고쳐 나간 버전(GoodCode)을 나란히 둡니다.
"이 코드는 왜 냄새가 나는가, 어떻게 고치면 되는가"를 커밋 단위로 따라가 보는 것이 목적입니다.

## 브랜치

| 브랜치 | 내용 |
|---|---|
| `main` | 문서만 둡니다. smell 분류표, 개선 커밋 목록, 설계, 학습 노트 |
| `BadCode` | smell 을 일부러 넣은 게시판 서비스. 언어별 폴더 `<언어>/board` |
| `GoodCode` | `BadCode` 에서 갈라져 나와 smell 을 **1건 = 1커밋** 으로 고친 버전 |

```
BadCode ──●  (초기 코드)
           \
GoodCode    ●──●──●── ... ──●   (개선 1건마다 커밋)
```

두 브랜치의 차이를 한 번에 보려면: `git diff BadCode GoodCode`, 한 건씩 보려면 [개선 커밋 목록](Docs/fix-log.md).

## 언어별 프로젝트

| 폴더 | 언어 / 환경 | 빌드·테스트 |
|---|---|---|
| `java/board` | Java 17, Spring Boot 3, Maven, H2 | `mvn test` |
| `javascript/board` | Node.js 22, Express 4 | `npm install && npm test` |
| `python/board` | Python 3.12, Flask 3, sqlite3 | `pip install -r requirements.txt && pytest` |
| `csharp/board` | .NET 8, ASP.NET Core, SQLite, xUnit | `dotnet test` |
| `cpp/board` | C++ (GCC, C++14), Makefile | `make test` |
| `c99/board` | C99 (GCC), Makefile | `make test` |
| `sql/board` | PostgreSQL 16 스크립트 | `./run_all.sh board` (README 참고) |
| `typescript/board` | TypeScript 5.9 (strict), Node.js 20+ | `npm install && npm run build && npm test` |
| `kotlin/board` | Kotlin 2.1, JVM 17, Maven | `mvn test` |

모든 언어가 같은 도메인(회원, 게시글, 댓글, 카테고리, 첨부, 검색, 알림, 감사 로그, 통계, 관리자)을 다룹니다.
BadCode 도 빌드와 테스트는 통과합니다. 실행하면 위험한 smell 은 테스트가 지나가지 않는 경로에 두었습니다.

## 주석 표시

- BadCode: smell 이 있는 줄 바로 위에 `// [BadCode][CTL-03] default 없는 switch` (Python 은 `#`, SQL 은 `--`)
- GoodCode: 고친 자리 바로 위에 `// [GoodCode][CTL-03] default 에서 알 수 없는 값을 예외로 처리`

분류코드(`CTL-03` 등)는 제가 영역별로 붙인 번호입니다. 뜻은 [분류표](Docs/smell-catalog.md)에 있습니다. 자세한 규칙은 [표시 규칙](Docs/conventions.md).

## 문서

| 문서 | 내용 |
|---|---|
| [Docs/smell-catalog.md](Docs/smell-catalog.md) | smell 분류표: 코드, 이름, 왜 문제인가, 개선 방향, BadCode 위치 |
| [Docs/fix-log.md](Docs/fix-log.md) | GoodCode 개선 커밋 목록: 커밋 id, 분류, 위치, 개선 내용 |
| [Docs/conventions.md](Docs/conventions.md) | 주석 표시 규칙 |
| [Docs/architecture.md](Docs/architecture.md) | 게시판 서비스 설계 |
| [Docs/study-notes.md](Docs/study-notes.md) | 정적분석과 code smell 학습 노트 (초안) |
| [Docs/discussions.md](Docs/discussions.md) | 판단이 갈리는 smell 정리 (초안) |
| [Docs/change-history.md](Docs/change-history.md) | 수정 이력 |

## 실행

```
git checkout BadCode      # 또는 GoodCode
cd java/board             # 다른 언어는 위 표의 폴더
mvn test
mvn spring-boot:run       # http://localhost:8080
```

## 언어 추가 방식

새 언어는 `BadCode` 브랜치에 `<언어>/board` 를 커밋하고, `GoodCode` 로 merge 한 뒤 개선을 1건 = 1커밋으로 쌓습니다.
같은 냄새는 언어가 달라도 같은 분류코드를 씁니다.

> 이전에 있던 언어별 샘플 파일은 이 구조로 옮기면서 정리했습니다(이력에는 남아 있습니다).
