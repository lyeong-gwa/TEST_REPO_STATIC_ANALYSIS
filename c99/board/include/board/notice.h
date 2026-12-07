/* notice.h - 공지글 목록, 상단 고정, 수정 권한 */
#ifndef BOARD_NOTICE_H
#define BOARD_NOTICE_H

#include <stddef.h>
#include "board.h"

struct notice_item {
    long post_id;
    int pinned;
    int views;
    struct notice_item *next;
};

size_t notice_collect(const struct board_store *store, struct notice_item *out, size_t cap);
int notice_activate(int status);
int notice_over_limit(int pinned_count, int limit);
int notice_can_edit(int grade, int is_admin, int is_owner, int locked, int archived, int draft);
long notice_view_sum(const struct notice_item *items, size_t count);
int notice_has_next(const struct notice_item *item);
int notice_set_title(char *dest, size_t cap, const char *title);
int notice_title_limit(void);
int notice_can_pin(unsigned int free_slots);
size_t notice_visible_count(struct member viewer, const struct notice_item *items, size_t count);
void notice_release(struct notice_item *items);
int notice_policy_summary(int role);
int notice_legacy_code(int code);

#endif
