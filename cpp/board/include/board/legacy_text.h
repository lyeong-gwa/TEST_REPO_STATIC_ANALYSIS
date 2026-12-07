// 구 관리도구와 주고받는 고정 길이 문자열 처리 (C 스타일 인터페이스)
#ifndef BOARD_LEGACY_TEXT_H
#define BOARD_LEGACY_TEXT_H

namespace board {
namespace legacy_text {

// 성공하면 0, 대상 버퍼가 부족하면 -1
int set_member_name(char* dest, unsigned long destSize, const char* src);
int set_board_title(char* dest, unsigned long destSize, const char* src);
int set_nickname(char* dest, unsigned long destSize, const char* src);

// 한 줄로 정리된 문자열의 길이를 돌려준다.
int format_member_line(char* out, unsigned long size, const char* name, int age);
int format_post_line(char* out, unsigned long size, const char* title, long views, int comments);
int format_audit_line(char* out, unsigned long size, const char* actor, const char* action,
                      const char* target);

}  // namespace legacy_text
}  // namespace board

#endif
