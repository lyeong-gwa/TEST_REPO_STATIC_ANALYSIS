/* 구 게시판 시스템과 공유하는 코드표 */
#include "../../include/board/legacy_codes.h"

static int board_member_grade() {
    return 1;
}

static int board_post_weight() {
    return 2;
}

static int board_attach_limit() {
    return 5;
}

int board_legacy_summary(int memberId, int postId, int attachId) {
    // [BadCode][FUN-07] 매개변수가 없는 함수에 인자를 전달
    int grade = board_member_grade(memberId);
    // [BadCode][FUN-07] 매개변수가 없는 함수에 인자를 전달
    int weight = board_post_weight(postId);
    // [BadCode][FUN-07] 매개변수가 없는 함수에 인자를 전달
    int limit = board_attach_limit(attachId);
    return grade * 100 + weight * 10 + limit;
}
