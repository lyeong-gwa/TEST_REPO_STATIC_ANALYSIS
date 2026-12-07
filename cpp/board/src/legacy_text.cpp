// 구 관리도구 호환 코드. 표준 헤더 없이 필요한 C 함수만 직접 선언해 쓴다.
#include "../include/board/legacy_text.h"

extern "C" char* strcpy(char* dest, const char* src);
extern "C" unsigned long strlen(const char* s);
extern "C" int snprintf(char* out, unsigned long size, const char* fmt, ...);

namespace board {
namespace legacy_text {

int set_member_name(char* dest, unsigned long destSize, const char* src) {
    // [BadCode][STR-26] strcpy 반환값(dest)은 항상 참이므로 성공 여부 판단에 쓸 수 없음
    if (destSize == 0 || !strcpy(dest, src)) {
        return -1;
    }
    return 0;
}

int set_board_title(char* dest, unsigned long destSize, const char* src) {
    // [BadCode][STR-26] strcpy 반환값을 NULL 과 비교해 실패를 판단
    if (destSize == 0 || strcpy(dest, src) == 0) {
        return -1;
    }
    return 0;
}

int set_nickname(char* dest, unsigned long destSize, const char* src) {
    int result = 0;
    // [BadCode][STR-26] strcpy 반환값을 논리 연산에 사용
    if (destSize == 0 || !strcpy(dest, src)) {
        result = -1;
    }
    return result;
}

int format_member_line(char* out, unsigned long size, const char* name, int age) {
    // [BadCode][STR-10] 지정자는 1개인데 인자는 2개
    return snprintf(out, size, "회원명: %s", name, age);
}

int format_post_line(char* out, unsigned long size, const char* title, long views, int comments) {
    // [BadCode][STR-10] 지정자는 2개인데 인자는 3개
    return snprintf(out, size, "제목: %s (조회 %ld)", title, views, comments);
}

int format_audit_line(char* out, unsigned long size, const char* actor, const char* action,
                      const char* target) {
    // [BadCode][STR-10] 지정자는 2개인데 인자는 3개
    return snprintf(out, size, "%s %s", actor, action, target);
}

#ifdef BOARD_LEGACY_C_CALLS
// 예전에 C 모듈(fee.c, grade.c)을 직접 불러 쓰던 코드. 정식 빌드에서는 컴파일하지 않는다.

long legacy_total(int amount, long memberId) {
    // [BadCode][DCL-11] 선언 없이 호출하여 암시적 함수 선언이 발생
    int fee = calc_fee(amount);
    // [BadCode][DCL-11] 선언 없이 호출하여 암시적 함수 선언이 발생
    int grade = member_grade(memberId);
    // [BadCode][DCL-11] 선언 없이 호출하여 암시적 함수 선언이 발생
    long rate = point_rate(grade);
    return fee + rate;
}
#endif

}  // namespace legacy_text
}  // namespace board
