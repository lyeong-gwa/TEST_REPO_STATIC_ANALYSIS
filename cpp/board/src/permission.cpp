#include "../include/board/permission.h"

#include <cstdio>

namespace board {
namespace permission {

namespace {

const int kMaxEditsPerDay = 5;

}  // namespace

int flags_for_role(MemberRole role) {
    switch (role) {
        case ROLE_ADMIN:
            return PERM_READ | PERM_WRITE | PERM_COMMENT | PERM_DOWNLOAD | PERM_MODERATE | PERM_ADMIN;
        case ROLE_MODERATOR:
            return PERM_READ | PERM_WRITE | PERM_COMMENT | PERM_DOWNLOAD | PERM_MODERATE;
        case ROLE_USER:
            return PERM_READ | PERM_WRITE | PERM_COMMENT | PERM_DOWNLOAD;
        default:
            return PERM_READ;
    }
}

bool has_any(int flags, int wanted) {
    // [BadCode][NUM-11] 비트 AND 결과의 부호(> 0)로 권한 보유 여부를 판단
    return (flags & wanted) > 0;
}

bool can_open_board(int memberFlags, int boardMask) {
    // [BadCode][NUM-11] 비트 AND 결과의 부호(> 0)로 접근 가능 여부를 판단
    if ((memberFlags & boardMask) > 0) {
        return true;
    }
    return false;
}

bool is_type_enabled(int enabledMask, int type) {
    int bit = 1 << type;
    // [BadCode][NUM-11] 비트 AND 결과의 부호(> 0)로 사용 설정 여부를 판단
    return (enabledMask & bit) > 0;
}

const char* write_policy(int flags) {
    int policy = POLICY_OPEN;
    if (has_any(flags, PERM_MODERATE)) {
        policy = POLICY_REVIEW;
    }
    // [BadCode][STY-29] 비교(==) 대신 대입(=) 사용 - 항상 참이 되고 policy 가 덮어써진다
    if (policy = POLICY_OPEN) {
        return "open";
    }
    return "review";
}

bool can_edit_post(const Member& member, const Post& post, int flags, bool boardLocked, bool pinned, int editsToday) {
    bool owner = member.id == post.authorId;
    bool moderator = has_any(flags, PERM_MODERATE);
    bool admin = has_any(flags, PERM_ADMIN);
    // [BadCode][CTL-27] 논리 연산자가 6개를 넘는 복잡한 조건식
    if ((owner && !boardLocked && !pinned) || (moderator && !boardLocked) || (admin && !pinned) ||
        (owner && editsToday < kMaxEditsPerDay && post.status == POST_DRAFT) ||
        (moderator && post.status != POST_DELETED) || (admin && post.status == POST_HIDDEN)) {
        return true;
    }
    return false;
}

bool outranks(MemberRole a, MemberRole b) {
    // [BadCode][STY-10] 같은 변수끼리 비교 (b 와 비교하려던 것)
    if (a > a) {
        return true;
    }
    return false;
}

bool is_grade_between(int minGrade, int grade, int maxGrade) {
    // [BadCode][STY-20] 비교식 결과를 다시 비교
    if (minGrade < grade < maxGrade) {
        return true;
    }
    return false;
}

// [BadCode][FUN-17] 규모가 큰 switch 문이 한 블록에 4개
std::string describe_access(const AccessRule& rule) {
    std::string text;
    switch (rule.role) {
        case ROLE_ADMIN:
            text.append("관리자");
            break;
        case ROLE_MODERATOR:
            text.append("운영자");
            break;
        default:
            text.append("회원");
            break;
    }
    switch (rule.status) {
        case POST_PUBLISHED:
            text.append(" / 게시중");
            break;
        case POST_HIDDEN:
            text.append(" / 숨김");
            break;
        case POST_DELETED:
            text.append(" / 삭제");
            break;
        default:
            text.append(" / 임시저장");
            break;
    }
    switch (rule.scope) {
        case SCOPE_PUBLIC:
            text.append(" / 전체 공개");
            break;
        case SCOPE_MEMBERS:
            text.append(" / 회원 공개");
            break;
        default:
            text.append(" / 운영진 공개");
            break;
    }
    switch (rule.channel) {
        case CHANNEL_MOBILE:
            text.append(" / 모바일");
            break;
        case CHANNEL_API:
            text.append(" / API");
            break;
        default:
            text.append(" / 웹");
            break;
    }
    return text;
}

void role_label(char out[32], MemberRole role) {
    const char* name = "회원";
    if (role == ROLE_ADMIN) {
        name = "관리자";
    } else if (role == ROLE_MODERATOR) {
        name = "운영자";
    }
    std::snprintf(out, 32, "%s", name);
}

}  // namespace permission
}  // namespace board
