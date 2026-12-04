# 판단이 갈리는 smell 정리 (초안)

> 만들면서 "이걸 smell 로 볼 것인가"를 고민한 지점들입니다. 지금의 선택과 다르게 볼 여지가 있습니다.

## 문자열 연결 (STR-02, STR-03)
- 쟁점: `s += x` 를 반복하는 것만 smell 인가, 식 안의 `"a" + b` 도 포함인가.
- 현재: 반복 누적과 리터럴 연결 모두 BadCode 에 표시했다. GoodCode 는 문자열 `+` 를 쓰지 않는다.

## 빈 switch 의 default (BLK-07, CTL-03)
- 쟁점: case 가 하나도 없는 switch 에 "default 없음"까지 따로 셀 것인가.
- 현재: 둘 다 표시했다(같은 줄에 두 코드).

## do { ... } while (false) (CTL-09, CTL-01, CTL-05)
- 쟁점: `continue` 가 반복하지 않고 빠져나가는 문제, 중간 탈출, 늘 거짓인 조건이 한 구조에 겹친다.
- 현재: 세 가지를 모두 표시했다.

## 빈 블록끼리의 겹침 (EXC-05~07, BLK-03~08)
- 쟁점: 빈 catch 는 "빈 catch"이면서 "의미 없는 블록"인가.
- 현재: 빈 블록은 그 블록 종류의 코드 하나만 붙였다. BLK-03 은 흐름 제어와 상관없는 독립 `{ }` 에만 쓴다.

## throws 와 throw (EXC-02, EXC-03)
- 쟁점: `throws Exception` 선언과 `throw new Exception()` 문장을 같은 smell 로 볼 것인가.
- 현재: 선언은 EXC-02, 문장은 EXC-03 으로 나눴다.

## skip() (API-03)
- 쟁점: 반환값만 확인하면 되는가, 음수 인자 검증까지 해야 하는가.
- 현재: GoodCode 는 둘 다 한다.

## 생성자에서 static 접근 (OOP-04)
- 쟁점: 생성자에서 정적 필드를 읽기만 해도 smell 인가.
- 현재: 쓰기만 smell 로 보되, GoodCode 생성자는 자기 정적 필드를 아예 건드리지 않는다.

## 래퍼 생성 (NUM-02~06)
- 쟁점: `new Integer(..)` 는 "Integer 전용" smell 과 "불필요한 래퍼" smell 둘 다인가.
- 현재: 둘 다 붙였다.

## 동작을 바꾸는 smell
- null 검사 순서(NUL-02, NUL-03)나 `equals(null)`(NUL-01)은 실제로 null 이 들어오면 예외가 난다.
  BadCode 가 테스트를 통과하도록, 이런 코드는 null 이 들어오지 않는 경로에 두었다.
