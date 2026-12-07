/* bookmark_rule.h - 즐겨찾기 정책 값 (bookmark.c 와 테스트가 각자 포함) */
// [GoodCode][PRE-06] 헤더 가드로 중복 포함을 막음
#ifndef BOARD_BOOKMARK_RULE_H
#define BOARD_BOOKMARK_RULE_H

struct bookmark_rule {
    int max_items;
    int page_size;
};

#define BOOKMARK_MAX_ITEMS 100
#define BOOKMARK_FLAG_STAR 1
#define BOOKMARK_FLAG_READ_LATER 2

#endif
