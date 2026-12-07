/* bookmark.h - 회원별 즐겨찾기 목록 */
#ifndef BOARD_BOOKMARK_H
#define BOARD_BOOKMARK_H

#include <stddef.h>
#include "board.h"

struct bookmark {
    long member_id;
    long post_id;
    int flags;
    int rank;
};

struct bookmark_list {
    struct bookmark *items;
    size_t count;
    size_t cap;
};

struct bookmark_counter {
    unsigned int views : 12;
    unsigned int starred : 1;
};

void bookmark_list_init(struct bookmark_list *list);
board_status bookmark_add(struct bookmark_list *list, long member_id, long post_id, int flags);
void bookmark_list_free(struct bookmark_list *list);
size_t bookmark_count_flagged(const struct bookmark *items, size_t count);
int bookmark_has_flag(int flags, int mask);
int bookmark_page_ok(int first, int page, int last);
int bookmark_label(const struct bookmark *item, char *out, size_t cap);
long bookmark_weight(const struct bookmark *items, size_t count);
int bookmark_trim(struct bookmark_list *list, int limit);
void bookmark_apply_counter(struct bookmark *item, struct bookmark_counter counter);
int bookmark_can_remove(int perm, int is_owner);
int bookmark_describe(const struct bookmark *item, char *out, size_t cap);
int bookmark_page_size(int page);
int bookmark_encode(int flags);

#endif
