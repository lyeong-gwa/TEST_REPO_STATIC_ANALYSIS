# 게시판 코어 (C99)

스터디 게시판 서비스의 C 코어 라이브러리. Java/JavaScript/Python/C# 판과 같은 도메인
(회원, 분류, 글, 댓글, 첨부, 검색, 알림, 감사 로그, 통계, 관리 기능)을 C99 로 구현했다.
외부 라이브러리 없이 표준 C 와 POSIX(파이프, fork, mkdtemp) 만 쓴다.

## 빌드와 테스트

```
make            # build/libboard.a, build/board-cli, build/board-tests
make test       # 테스트 실행 (실패가 있으면 종료 코드 1)
make clean
```

- 컴파일러 옵션: `-std=c99 -D_POSIX_C_SOURCE=200809L -Wall -Wextra -O2 -g`
- 경고를 오류로 다루려면 `make EXTRA_WARN="-Werror -pedantic"`.
- 검증 이미지: `gcc:14`.

## 구성

| 경로 | 내용 |
|---|---|
| `include/board/board.h` | 공통 상수, 상태 코드, 엔티티 구조체, 저장소(`struct board_store`), 페이지 계산 |
| `include/board/*.h`, `src/*.c` | 모듈별 API 와 구현: text, paging, store, category, member, post, comment, notify, audit, attachment, search, report |
| `cli/board_cli.c` | 관리 도구. 실행할 때마다 데모 데이터로 저장소를 만들고 명령 하나를 수행 |
| `tests/` | 자체 테스트 실행기(`unit.h`, `test_main.c`)와 단위 테스트 |

## 관리 도구 예

```
./build/board-cli demo
./build/board-cli list 1 10
./build/board-cli search 게시판
./build/board-cli stats
BOARD_UPLOAD_DIR=/tmp/uploads ./build/board-cli attach 10 ./guide.txt
```

환경 변수: `BOARD_UPLOAD_DIR` (첨부 저장 디렉터리, 기본 `/tmp`), `BOARD_MAILER` (sendmail 호환 프로그램,
기본 `/usr/sbin/sendmail`), `BOARD_AUDIT_DEBUG` (감사 로그 추적 출력).
