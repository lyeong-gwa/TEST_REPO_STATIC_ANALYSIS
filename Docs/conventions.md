# 주석 표시 규칙

## 형식

| 브랜치 | 위치 | 형식 |
|---|---|---|
| BadCode | smell 이 있는 줄 **바로 위** 한 줄 | `// [BadCode][분류코드] 설명` |
| GoodCode | 고친 코드 **바로 위** 한 줄 | `// [GoodCode][분류코드] 설명` |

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
