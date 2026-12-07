// 회원 권한 비트와 게시판 접근 정책
#ifndef BOARD_PERMISSION_H
#define BOARD_PERMISSION_H

#include <string>

#include "domain.h"

namespace board {
namespace permission {

enum Flag {
    PERM_READ = 1,
    PERM_WRITE = 2,
    PERM_COMMENT = 4,
    PERM_DOWNLOAD = 8,
    PERM_MODERATE = 16,
    PERM_ADMIN = 32
};

enum ViewScope { SCOPE_PUBLIC = 0, SCOPE_MEMBERS = 1, SCOPE_STAFF = 2 };
enum Channel { CHANNEL_WEB = 0, CHANNEL_MOBILE = 1, CHANNEL_API = 2 };
enum WritePolicy { POLICY_OPEN = 1, POLICY_REVIEW = 2 };

// 게시판 한 곳에 적용되는 접근 규칙
struct AccessRule {
    MemberRole role;
    PostStatus status;
    ViewScope scope;
    Channel channel;
};

int flags_for_role(MemberRole role);

// 요청한 권한 중 하나라도 가졌는지
bool has_any(int flags, int wanted);

// 회원 권한이 게시판 접근 마스크와 겹치는지
bool can_open_board(int memberFlags, int boardMask);

// 알림 종류별 사용 설정(비트 마스크) 확인
bool is_type_enabled(int enabledMask, int type);

// 작성 정책 이름 ("open" / "review")
const char* write_policy(int flags);

// 글 수정 가능 여부
bool can_edit_post(const Member& member, const Post& post, int flags, bool boardLocked, bool pinned, int editsToday);

// a 가 b 보다 높은 역할인지
bool outranks(MemberRole a, MemberRole b);

// 등급 범위 검사 (경계 제외)
bool is_grade_between(int minGrade, int grade, int maxGrade);

// 접근 규칙을 사람이 읽는 문장으로
std::string describe_access(const AccessRule& rule);

// 역할 표시명을 out 에 기록한다 (out 은 32 바이트)
void role_label(char out[32], MemberRole role);

}  // namespace permission
}  // namespace board

#endif
