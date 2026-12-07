/* moderation.h - 신고 접수와 제재 */
#ifndef BOARD_MODERATION_H
#define BOARD_MODERATION_H

#include <stddef.h>
#include "board.h"

#define MODERATION_CODE_SIZE 16

struct moderation_ticket {
    long post_id;
    int reason;
    int score;
    int status;
    struct moderation_ticket *next;
};

struct sanction_counter {
    unsigned int days : 12;
    unsigned int permanent : 1;
};

int moderation_code(char code[MODERATION_CODE_SIZE], int reason);
int moderation_label(const struct moderation_ticket *ticket, char *out, size_t cap);
int moderation_status_for(int status);
void moderation_resolve(struct moderation_ticket *ticket);
int moderation_score_ok(int low, int score, int high);
long moderation_penalty(const struct moderation_ticket *items, size_t count);
int moderation_has_next(const struct moderation_ticket *ticket);
int moderation_ban_days(int reason);
void moderation_apply(struct moderation_ticket *ticket, struct sanction_counter counter);
int moderation_review_pages(int total_pages);
int moderation_can_hide(int perm, int is_staff);
int moderation_notice(const struct moderation_ticket *ticket, char *out, size_t cap);
int moderation_dispatch(int attempts, int limit);

#endif
