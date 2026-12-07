/* notice_rule.h - 공지 정책 값 (notice.c 와 테스트가 각자 포함) */
// [BadCode][PRE-06] 헤더 가드가 없는 헤더 (두 파일에서 포함됨)
struct notice_rule {
    int max_pinned;
    int active_status;
};

#define NOTICE_ACTIVE 1
#define NOTICE_MAX_PINNED 3
