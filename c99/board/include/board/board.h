/*
 * board.h - 게시판 코어 공통 정의 (회원, 분류, 글, 댓글, 첨부, 저장소)
 *
 * 모든 데이터는 struct board_store 하나에 메모리로 들고 있고,
 * 파일 입출력은 첨부(attachment.c), 감사 로그(audit.c), 리포트(report.c) 가 맡는다.
 */
#ifndef BOARD_BOARD_H
#define BOARD_BOARD_H

#include <stddef.h>
#include <time.h>

#define BOARD_VERSION "1.4.2"

#define BOARD_LOGIN_MIN 4
#define BOARD_LOGIN_MAX 20
#define BOARD_NICKNAME_MAX 20
#define BOARD_EMAIL_MAX 100
#define BOARD_PASSWORD_MIN 8
#define BOARD_HASH_HEX_LEN 16
#define BOARD_TITLE_MAX 200
#define BOARD_CONTENT_MAX 20000
#define BOARD_TAGS_MAX 500
#define BOARD_CODE_MAX 20
#define BOARD_CATEGORY_NAME_MAX 50
#define BOARD_COMMENT_MAX 1000
#define BOARD_FILE_NAME_MAX 100
#define BOARD_CONTENT_TYPE_MAX 64
#define BOARD_PATH_MAX 512
#define BOARD_LINE_MAX 256
#define BOARD_PAGE_SIZE_DEFAULT 20
#define BOARD_PAGE_SIZE_MAX 100
#define BOARD_MAX_LINKS 5

/* 기능 토글: 빌드 옵션 -DBOARD_ENABLE_LIKES=0 으로 끈다 */
#ifndef BOARD_ENABLE_LIKES
#define BOARD_ENABLE_LIKES 1
#endif
// [GoodCode][PRE-04] 파라미터 이름을 지시자와 겹치지 않는 flag 로 변경
#define BOARD_FEATURE_ON(flag) ((flag) + 0 != 0)

#ifdef BOARD_LEGACY_LIMITS
/* 구 버전(1.x) 화면 제한. 현재 빌드에서는 정의하지 않는다. */
// [GoodCode][PRE-03] defined 는 매크로 이름에만 쓰고 비교식은 분리
#if defined(BOARD_TITLE_MAX) && BOARD_TITLE_MAX > 100
#undef BOARD_TITLE_MAX
#define BOARD_TITLE_MAX 100
#endif
#endif

typedef enum {
    BOARD_OK = 0,
    BOARD_ERR_INVALID,
    BOARD_ERR_NOT_FOUND,
    BOARD_ERR_DUPLICATE,
    BOARD_ERR_FORBIDDEN,
    BOARD_ERR_NO_MEMORY,
    BOARD_ERR_IO
} board_status;

typedef enum {
    ROLE_USER = 0,
    ROLE_MANAGER = 1,
    ROLE_ADMIN = 2
} member_role;

typedef enum {
    POST_PUBLISHED = 'P',
    POST_HIDDEN = 'H',
    POST_DELETED = 'D'
} post_status;

struct member {
    long id;
    char login_id[BOARD_LOGIN_MAX + 1];
    char nickname[BOARD_NICKNAME_MAX + 1];
    char email[BOARD_EMAIL_MAX + 1];
    char password_hash[BOARD_HASH_HEX_LEN + 1];
    member_role role;
    int active;
    time_t created_at;
};

struct category {
    long id;
    char code[BOARD_CODE_MAX + 1];
    char name[BOARD_CATEGORY_NAME_MAX + 1];
    int sort_order;
    int writable;
    member_role min_write_role;
};

struct post {
    long id;
    long category_id;
    long author_id;
    char title[BOARD_TITLE_MAX + 1];
    char *content;
    post_status status;
    int view_count;
    int like_count;
    int notice;
    char tags[BOARD_TAGS_MAX + 1];
    time_t created_at;
    time_t updated_at;
};

struct comment {
    long id;
    long post_id;
    long author_id;
    long parent_id; /* 0 이면 최상위 댓글 */
    char content[BOARD_COMMENT_MAX + 1];
    int deleted;
    time_t created_at;
};

struct attachment {
    long id;
    long post_id;
    char original_name[BOARD_FILE_NAME_MAX + 1];
    char stored_name[BOARD_FILE_NAME_MAX + 1];
    long size_bytes;
    char content_type[BOARD_CONTENT_TYPE_MAX + 1];
    time_t created_at;
};

struct post_like {
    long post_id;
    long member_id;
};

struct board_page {
    int page;
    int size;
};

struct board_store {
    struct member *members;
    size_t member_count;
    size_t member_cap;
    struct category *categories;
    size_t category_count;
    size_t category_cap;
    struct post *posts;
    size_t post_count;
    size_t post_cap;
    struct comment *comments;
    size_t comment_count;
    size_t comment_cap;
    struct attachment *attachments;
    size_t attachment_count;
    size_t attachment_cap;
    struct post_like *likes;
    size_t like_count;
    size_t like_cap;
    long next_id;
    char upload_dir[BOARD_PATH_MAX];
};

/* store.c */
board_status board_store_init(struct board_store *store, const char *upload_dir);
void board_store_destroy(struct board_store *store);
size_t board_grow_cap(size_t cap, size_t needed);
long board_next_id(struct board_store *store);
const char *board_status_text(board_status status);
board_status board_seed_demo(struct board_store *store);
board_status board_snapshot_touch(const char *path, const char *label);
board_status board_snapshot_version(const char *path, char *out, size_t cap);

/* paging.c */
struct board_page paging_parse(const char *page_text, const char *size_text);
size_t paging_offset(const struct board_page *page);
int paging_total_pages(long total, int size);
long paging_parse_id(const char *text);

#endif
