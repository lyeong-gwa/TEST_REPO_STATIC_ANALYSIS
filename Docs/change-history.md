# 수정 이력

| 날짜 | 내용 |
|---|---|
| 2026-12-05 | 저장소 구조 개편. 기존 언어별 샘플 파일 정리, `main` 은 문서 전용으로 전환 |
| 2026-12-05 | `BadCode` 브랜치: Java 게시판 서비스 초기 코드 (smell 99종, 위치 263곳) |
| 2026-12-05 | `GoodCode` 브랜치: BadCode 에서 갈라져 개선 커밋 227개 (개선 243건, 인접 개선 13묶음은 한 커밋), 테스트 통과 |
| 2026-12-05 | 문서 초안: 분류표, 개선 커밋 목록, 표시 규칙, 설계, 학습 노트, 쟁점 정리 |
| 2026-12-05 | `BadCode` 브랜치: JavaScript, Python, C#, C++, C(C99), SQL 게시판 추가 (언어별 1커밋) |
| 2026-12-05 | `GoodCode` 브랜치: BadCode merge 후 언어별 개선 커밋 288개 (JavaScript 66, Python 44, C# 47, C++ 63, C 48, SQL 20) |
| 2026-12-05 | 분류표 확장: 새 영역 FUN(함수), MEM(메모리), VAR(가변 인자), PRE(전처리기), SQL. 같은 냄새는 언어가 달라도 같은 코드 |
| 2026-12-05 | Python 쓰지 않는 import 정리: BadCode `c18f249` (posts.py), GoodCode `72bfb63` (audit.py), `045d16f` (merge 로 빠진 PostDraft import 복원) |
| 2026-12-05 | Java smell 50종 추가: `BadCode` 1커밋, `GoodCode` 는 merge 후 개선 커밋 78개. 이미 있던 smell 위치와 겹치는 곳은 표시만 덧붙임. 알림 제목 하나("운영 알림")와 답글 알림 접두어("[댓글]") 문구가 바뀜 |
| 2026-12-07 | 7개 언어 smell 확대: smell 종류마다 BadCode 에 3~4곳. `BadCode` 언어별 1커밋(7개), `GoodCode` 는 merge 후 개선 커밋 1290개 (Java 110, JavaScript 296, Python 311, C# 233, C++ 192, C 147, SQL 1) |
| 2026-12-07 | 분류표 확장: smell 432종, 위치 1838곳. 새 영역 DCL(선언과 변수), MOD(모듈과 import), REG(정규식), FRM(프레임워크와 마크업), AST(assert 사용). 여러 언어가 함께 쓰는 코드는 설명을 언어 중립적으로 다듬음 |
| 2026-12-08 | `BadCode` 브랜치: TypeScript, Kotlin 게시판 추가 (언어별 1커밋). `GoodCode` 는 merge 후 개선 커밋 352개 (TypeScript 207, Kotlin 145). 분류코드는 각각 JavaScript, Java 와 같음 |
| 2026-12-08 | JavaScript `package.json` 설명 문구 정리 (BadCode 커밋을 GoodCode 로 merge) |
| 2026-12-08 | TypeScript, Kotlin 보강: TypeScript smell 68종 -> 84종(위치 221 -> 269, 브라우저 쪽 코드 추가), Kotlin 50종 -> 51종(위치 154 -> 157). `BadCode` 언어별 1커밋, `GoodCode` 는 merge 후 개선 커밋 90개 (TypeScript 68, Kotlin 22) |
