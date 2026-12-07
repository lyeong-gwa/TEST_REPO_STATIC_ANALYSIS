// 구 관리도구 호환 코드. 표준 헤더 없이 필요한 C 함수만 직접 선언해 쓴다.
#include "../include/board/legacy_text.h"

extern "C" char* strcpy(char* dest, const char* src);
extern "C" unsigned long strlen(const char* s);
extern "C" int snprintf(char* out, unsigned long size, const char* fmt, ...);

namespace board {
namespace legacy_text {

int set_member_name(char* dest, unsigned long destSize, const char* src) {
    // [GoodCode][STR-26] 길이를 직접 비교해 오류를 판단한 뒤 복사
    if (destSize == 0 || strlen(src) >= destSize) {
        return -1;
    }
    strcpy(dest, src);
    return 0;
}

int set_board_title(char* dest, unsigned long destSize, const char* src) {
    // [GoodCode][STR-26] 길이를 직접 비교해 오류를 판단한 뒤 복사
    if (destSize == 0 || strlen(src) >= destSize) {
        return -1;
    }
    strcpy(dest, src);
    return 0;
}

int set_nickname(char* dest, unsigned long destSize, const char* src) {
    int result = 0;
    // [GoodCode][STR-26] 길이를 직접 비교해 오류를 판단한 뒤 복사
    if (destSize == 0 || strlen(src) >= destSize) {
        result = -1;
    } else {
        strcpy(dest, src);
    }
    return result;
}

int format_member_line(char* out, unsigned long size, const char* name, int age) {
    // [GoodCode][STR-10] 지정자와 인자 개수를 일치시킴
    return snprintf(out, size, "회원명: %s, 나이: %d", name, age);
}

int format_post_line(char* out, unsigned long size, const char* title, long views, int comments) {
    // [GoodCode][STR-10] 지정자와 인자 개수를 일치시킴
    return snprintf(out, size, "제목: %s (조회 %ld, 댓글 %d)", title, views, comments);
}

int format_audit_line(char* out, unsigned long size, const char* actor, const char* action,
                      const char* target) {
    // [GoodCode][STR-10] 지정자와 인자 개수를 일치시킴
    return snprintf(out, size, "%s %s %s", actor, action, target);
}

#ifdef BOARD_LEGACY_C_CALLS
// 예전에 C 모듈(fee.c, grade.c)을 직접 불러 쓰던 코드. 정식 빌드에서는 컴파일하지 않는다.
// [GoodCode][DCL-11] 호출 전에 함수 원형을 선언
extern "C" int calc_fee(int amount);
// [GoodCode][DCL-11] 호출 전에 함수 원형을 선언
extern "C" int member_grade(long memberId);
// [GoodCode][DCL-11] 호출 전에 함수 원형을 선언
extern "C" long point_rate(int grade);

long legacy_total(int amount, long memberId) {
    int fee = calc_fee(amount);
    int grade = member_grade(memberId);
    long rate = point_rate(grade);
    return fee + rate;
}
#endif

}  // namespace legacy_text
}  // namespace board
