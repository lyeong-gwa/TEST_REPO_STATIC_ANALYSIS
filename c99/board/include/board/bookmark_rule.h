/* bookmark_rule.h - 즐겨찾기 정책 값 (bookmark.c 와 테스트가 각자 포함) */
// [BadCode][PRE-06] 헤더 가드가 없는 헤더 (두 파일에서 포함됨)
struct bookmark_rule {
    int max_items;
    int page_size;
};

#define BOOKMARK_MAX_ITEMS 100
#define BOOKMARK_FLAG_STAR 1
#define BOOKMARK_FLAG_READ_LATER 2
