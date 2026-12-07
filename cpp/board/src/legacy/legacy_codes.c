/* 구 게시판 시스템과 공유하는 코드표 */
#include "../../include/board/legacy_codes.h"

static int board_member_grade(int memberId) {
    return memberId > 0 ? 1 : 0;
}

static int board_post_weight(int postId) {
    return postId > 0 ? 2 : 0;
}

static int board_attach_limit(int attachId) {
    return attachId >= 0 ? 5 : 0;
}

int board_legacy_summary(int memberId, int postId, int attachId) {
    // [GoodCode][FUN-07] 매개변수를 선언하고 정의한 함수에 인자를 전달
    int grade = board_member_grade(memberId);
    // [GoodCode][FUN-07] 매개변수를 선언하고 정의한 함수에 인자를 전달
    int weight = board_post_weight(postId);
    // [GoodCode][FUN-07] 매개변수를 선언하고 정의한 함수에 인자를 전달
    int limit = board_attach_limit(attachId);
    return grade * 100 + weight * 10 + limit;
}
