# Board (C++)

게시판 서비스의 C++ 코어. Java 판(`java/board`)과 같은 도메인(회원, 게시글, 댓글, 카테고리, 첨부파일, 검색,
알림, 감사 로그, 통계, 관리자)을 메모리 저장소 + 파일 저장소로 구현한 라이브러리와 작은 CLI 다.
외부 라이브러리 없이 GCC(gcc:14 이미지)와 GNU make 만으로 빌드한다.

- `include/board/`  공개 헤더
- `src/`            코어 라이브러리 (`libboard.a`)
- `src/legacy/`     구 관리도구(콘솔 리포트) 연동 코드. 구 툴체인과 맞추기 위해 `-std=gnu++98` 로 빌드한다.
                    이 모듈이 포함하는 헤더(`platform.h`, `domain.h`, `text_utils.h`, `statistics.h`)는 C++98 문법만 쓴다.
- `app/main.cpp`    CLI (`board demo`, `board search <단어>`, `board stats`, `board export <디렉터리>`)
- `tests/`          자체 테스트 러너 (외부 의존성 없음)

```
make            # build/libboard.a, build/board, build/board_tests
make test       # 테스트 실행
./build/board demo
```

첨부파일과 감사 로그는 `BOARD_DATA_DIR`(기본 `./data`) 아래에 저장한다.
