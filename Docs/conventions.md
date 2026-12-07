# 주석 표시 규칙

## 형식

| 브랜치 | 위치 | 형식 |
|---|---|---|
| BadCode | smell 이 있는 줄 **바로 위** 한 줄 | `// [BadCode][분류코드] 설명` |
| GoodCode | 고친 코드 **바로 위** 한 줄 | `// [GoodCode][분류코드] 설명` |

- 주석 기호는 언어를 따릅니다: Java/JavaScript/C#/C++/C 는 `//`, Python 은 `#`, SQL 은 `--`.
- 한 줄에 smell 이 둘 이상이면 코드를 이어 씁니다: `// [BadCode][NUM-02][NUM-05] new Integer() 로 래퍼 생성`
- Javadoc 안의 smell(DOC-01, DOC-02)은 Javadoc 안에 ` * [BadCode][DOC-01] ...` 로 해당 태그 바로 위에 적습니다.
- 같은 파일에서 BadCode 표시와 GoodCode 표시는 분류코드별로 개수가 같습니다.
- smell 을 없애는 방식으로 고쳤다면(예: 빈 블록 삭제) GoodCode 표시는 그 자리에서 가장 가까운 줄 위에 둡니다.

## 어느 줄을 가리키나

표시 바로 다음 줄이 smell 이 시작되는 줄입니다.

- 메서드·클래스: 선언 줄 (애너테이션이 있으면 첫 애너테이션 위에 표시)
- 블록: `catch (...)`, `if (...)`, `for (...)`, `while (...)`, `switch (...)`, `try {`, `static {`, `synchronized` 줄
- 식: 그 식이 있는 문장 줄
- 몇 가지는 smell 의 성격에 맞춰 이렇게 정했습니다.
  - CON-01(이중 검사 잠금): `synchronized` 줄
  - OOP-03(equals/hashCode): 클래스 선언 줄
  - COL-02(반복문 배열 복사): 반복문 머리 줄
  - EXC-01(finally 안 return/throw): finally 안의 `return`/`throw` 줄
  - EXC-02 는 `throws` 선언, EXC-03 은 `throw new ...` 문장
  - RES-01(DB 자원): 누수 하나에 `getConnection()` 줄과 Statement 줄 두 곳
  - OOP-01(상수 인터페이스): 인터페이스 선언 줄과 그 인터페이스를 구현한 클래스 줄

## 주의

- 비어 있어야 의미가 있는 블록(빈 catch 등) **안에는** 표시나 다른 주석을 넣지 않습니다. 주석이 들어가면 "빈 블록"이 아니게 되기 때문입니다.
- 서식 자체가 smell 인 곳(STY-03 들여쓰기, STY-04 공백)은 자동 포매터를 돌리면 사라집니다. 이 저장소에는 포매터를 적용하지 않습니다.
- STR-11 은 문자열 안에 보이지 않는 제어 문자가 실제로 들어 있습니다. 편집기에 따라 보이지 않을 수 있습니다.

## 언어별로 정한 것

- **Python**
  - 반복문 밖의 `break`/`continue`(CTL-18)는 Python 3 에서 문법 오류입니다. 아무 데서도 import 하지 않는 스크립트 2개에만 두었고, BadCode 에서는 그 두 파일이 컴파일되지 않는 것이 의도입니다.
  - `<>` 연산자(STY-12)는 파일 첫머리의 `from __future__ import barry_as_FLUFL` 로 동작하게 했습니다. 그 파일에는 이 smell 만 둡니다.
  - 중복 분기(CTL-15)는 첫 `if` 줄, 빈 except(BLK-09)는 `except` 줄, docstring 누락(DOC-04)은 `def`/`class` 줄에 표시합니다.
- **C#**
  - catch 순서(EXC-08)는 일반 예외를 먼저 잡으면 컴파일되지 않아 `when` 필터가 붙은 일반 catch 를 앞에 둡니다.
  - finally 안 return/throw(EXC-01)는 `throw` 형태만 가능합니다.
  - break 없는 switch(CTL-23)는 `return`/`goto case` 로 끝나는 case 로 표현했습니다.
  - 스레드 강제 정지(CON-09)는 `Abort`/`Suspend` 이며, .NET 8 에서는 실행하면 예외가 나므로 테스트가 부르지 않는 관리자 기능에만 둡니다.
- **JavaScript**: strict 모드에서만 오류가 되는 smell(FUN-01, API-04, STY-08)이 있어 `'use strict'` 를 쓰지 않습니다.
- **C++ / C**
  - 가변 인자(VAR-01 등)는 `va_start` 줄에 표시합니다.
  - `#include` 순서(PRE-01)는 늦게 나온 `#include` 줄에 표시합니다.
  - C++ 는 `auto_ptr` 때문에 C++14 로 빌드하고, `legacy/` 폴더만 C++98 로 빌드합니다.
- **SQL**
  - 표시는 문장의 첫 줄(`SELECT`, `INSERT INTO`, `UPDATE`, `DELETE FROM`, `CREATE VIEW`)에 둡니다.
  - 실행하면 실패하는 smell(SQL-01 컬럼·값 개수 불일치, SQL-02 중복 별칭)은 `run_all.sh` 가 실행하지 않는 `maintenance/legacy/` 에만 있습니다.

## Java 추가분 (2026-12-05)

- `java/board/src/legacy/java` 는 Java 8 로 따로 컴파일합니다(`pom.xml` 의 `legacy-java8` 실행). 밑줄 하나짜리 이름(STY-16)이 최신 Java 에서는 컴파일되지 않기 때문입니다.
- 한 줄이 원래 smell 과 새 smell 을 함께 가지면 코드를 이어 씁니다(예: `[EXC-05][RES-01]`). 같은 코드가 겹치면 한 번만 적습니다.

## 7개 언어 추가분 (2026-12-07)

- 모든 언어에서 smell 종류마다 BadCode 에 3~4곳을 두었습니다(같은 냄새를 여러 모양으로 보기 위해서).
- 새 영역: DCL(선언과 변수), MOD(모듈과 import), REG(정규식), FRM(프레임워크와 마크업), AST(assert 사용).
- JavaScript 에는 브라우저 쪽 코드가 함께 있습니다: `public/` (AngularJS 조각, HTML), `src/web/ui/*.jsx`·`src/web/client/` (React·Vue 스타일 조각).
- 한 줄에 같은 분류코드가 겹치면 한 번만 적습니다.

## TypeScript, Kotlin 추가분 (2026-12-08)

- 같은 냄새는 TypeScript 는 JavaScript 와, Kotlin 은 Java 와 같은 분류코드를 씁니다. 언어에 없는 냄새(예: Kotlin 의 record)는 넣지 않았습니다.
- 주석 기호는 둘 다 `//` 입니다. smell 종류마다 BadCode 에 3~4곳을 둡니다.
- TypeScript 테스트는 빌드 산출물(`dist/tests`)에서 돌기 때문에 `npm run build` 를 먼저 합니다.
- TypeScript 에도 브라우저 쪽 코드가 있습니다: `public/*.html`, AngularJS·Vue 스타일 조각, `.tsx`(React), CommonJS 모듈.
