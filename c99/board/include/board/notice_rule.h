/* notice_rule.h - 공지 정책 값 (notice.c 와 테스트가 각자 포함) */
// [GoodCode][PRE-06] 헤더 가드로 중복 포함을 막음
#ifndef BOARD_NOTICE_RULE_H
#define BOARD_NOTICE_RULE_H

struct notice_rule {
    int max_pinned;
    int active_status;
};

#define NOTICE_ACTIVE 1
#define NOTICE_MAX_PINNED 3

#endif
