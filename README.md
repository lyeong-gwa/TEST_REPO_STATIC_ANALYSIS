# TEST_REPO_STATIC_ANALYSIS

코드 정적분석과 **code smell** 을 개인적으로 공부하기 위한 저장소입니다.
작은 게시판 서비스를 하나 만들어, 일부러 smell 을 넣은 버전(BadCode)과 그것을 한 건씩 고쳐 나간 버전(GoodCode)을 나란히 둡니다.
"이 코드는 왜 냄새가 나는가, 어떻게 고치면 되는가"를 커밋 단위로 따라가 보는 것이 목적입니다.

## 브랜치

| 브랜치 | 내용 |
|---|---|
| `main` | 문서만 둡니다. smell 분류표, 개선 커밋 목록, 설계, 학습 노트 |
| `BadCode` | smell 을 일부러 넣은 게시판 서비스 (Spring Boot 3, Java 17, Maven, H2) |
| `GoodCode` | `BadCode` 에서 갈라져 나와 smell 을 **1건 = 1커밋** 으로 고친 버전 |

```
BadCode ──●  (초기 코드)
           \
GoodCode    ●──●──●── ... ──●   (개선 1건마다 커밋)
```

두 브랜치의 차이를 한 번에 보려면: `git diff BadCode GoodCode`, 한 건씩 보려면 [개선 커밋 목록](Docs/fix-log.md).

## 주석 표시

- BadCode: smell 이 있는 줄 바로 위에 `// [BadCode][CTL-03] default 없는 switch`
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
cd java/board
mvn test
mvn spring-boot:run       # http://localhost:8080
```

## 앞으로

다른 언어도 같은 방식으로 추가할 예정입니다. 코드 브랜치에 `<언어>/<프로젝트>` 폴더를 더하고, 분류표에 언어별 smell 을 덧붙입니다.

> 이전에 있던 언어별 샘플 파일은 이 구조로 옮기면서 정리했습니다(이력에는 남아 있습니다).
