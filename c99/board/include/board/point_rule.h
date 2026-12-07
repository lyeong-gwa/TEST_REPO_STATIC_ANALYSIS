/* point_rule.h - 활동 포인트 정책 값 (point.c 와 테스트가 각자 포함) */
// [GoodCode][PRE-06] 헤더 가드로 중복 포함을 막음
#ifndef BOARD_POINT_RULE_H
#define BOARD_POINT_RULE_H

struct point_rule {
    int post_reward;
    int comment_reward;
};

#define POINT_POST_REWARD 10
#define POINT_COMMENT_REWARD 2
#define POINT_GRADE_GOLD 3

#endif
