#include "../include/board/permission.h"

#include <cstdio>

namespace board {
namespace permission {

namespace {

const int kMaxEditsPerDay = 5;

// 항목별 표시 문구
const char* role_text(MemberRole role) {
    switch (role) {
        case ROLE_ADMIN:
            return "관리자";
        case ROLE_MODERATOR:
            return "운영자";
        default:
            return "회원";
    }
}

const char* status_text(PostStatus status) {
    switch (status) {
        case POST_PUBLISHED:
            return "게시중";
        case POST_HIDDEN:
            return "숨김";
        case POST_DELETED:
            return "삭제";
        default:
            return "임시저장";
    }
}

const char* scope_text(ViewScope scope) {
    switch (scope) {
        case SCOPE_PUBLIC:
            return "전체 공개";
        case SCOPE_MEMBERS:
            return "회원 공개";
        default:
            return "운영진 공개";
    }
}

const char* channel_text(Channel channel) {
    switch (channel) {
        case CHANNEL_MOBILE:
            return "모바일";
        case CHANNEL_API:
            return "API";
        default:
            return "웹";
    }
}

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
    // [GoodCode][NUM-11] 0 이 아닌지(!= 0)로 판단
    return (flags & wanted) != 0;
}

bool can_open_board(int memberFlags, int boardMask) {
    // [GoodCode][NUM-11] 0 이 아닌지(!= 0)로 판단
    if ((memberFlags & boardMask) != 0) {
        return true;
    }
    return false;
}

bool is_type_enabled(int enabledMask, int type) {
    int bit = 1 << type;
    // [GoodCode][NUM-11] 0 이 아닌지(!= 0)로 판단
    return (enabledMask & bit) != 0;
}

const char* write_policy(int flags) {
    int policy = POLICY_OPEN;
    if (has_any(flags, PERM_MODERATE)) {
        policy = POLICY_REVIEW;
    }
    // [GoodCode][STY-29] 동등 비교 연산자(==) 사용
    if (policy == POLICY_OPEN) {
        return "open";
    }
    return "review";
}

bool can_edit_post(const Member& member, const Post& post, int flags, bool boardLocked, bool pinned, int editsToday) {
    bool owner = member.id == post.authorId;
    bool moderator = has_any(flags, PERM_MODERATE);
    bool admin = has_any(flags, PERM_ADMIN);
    // [GoodCode][CTL-27] 조건을 작성자/운영자/관리자 단위로 나눠 이름을 붙임
    bool ownerEdit = (owner && !boardLocked && !pinned) ||
                     (owner && editsToday < kMaxEditsPerDay && post.status == POST_DRAFT);
    bool moderatorEdit = (moderator && !boardLocked) || (moderator && post.status != POST_DELETED);
    bool adminEdit = (admin && !pinned) || (admin && post.status == POST_HIDDEN);
    return ownerEdit || moderatorEdit || adminEdit;
}

bool outranks(MemberRole a, MemberRole b) {
    // [GoodCode][STY-10] 두 회원의 역할을 비교
    if (a > b) {
        return true;
    }
    return false;
}

bool is_grade_between(int minGrade, int grade, int maxGrade) {
    // [GoodCode][STY-20] 논리 연산자로 범위 검사
    if (minGrade < grade && grade < maxGrade) {
        return true;
    }
    return false;
}

// [GoodCode][FUN-17] 항목별 판단은 위의 도우미 함수로 분리하고 여기서는 조합만 한다
std::string describe_access(const AccessRule& rule) {
    std::string text;
    text.append(role_text(rule.role));
    text.append(" / ").append(status_text(rule.status));
    text.append(" / ").append(scope_text(rule.scope));
    text.append(" / ").append(channel_text(rule.channel));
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
