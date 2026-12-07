/* inquiry.h - 1:1 문의 접수, 답변 권한, 재전송 */
#ifndef BOARD_INQUIRY_H
#define BOARD_INQUIRY_H

#include <stddef.h>
#include "board.h"

struct inquiry {
    long id;
    long member_id;
    int status;
    int priority;
    int attempts;
    char *answer;
    char title[BOARD_TITLE_MAX + 1];
};

size_t inquiry_count_urgent(const struct inquiry *items, size_t count);
int inquiry_has_reply_right(int rights, int need);
void inquiry_close(struct inquiry *item);
int inquiry_can_answer(int grade, int is_staff, int is_owner, int closed, int spam, int locked);
int inquiry_summary(const struct inquiry *item, char *out, size_t cap);
long inquiry_total_wait(const struct inquiry *items, size_t count);
int inquiry_escalate(struct inquiry *item);
void inquiry_clear(struct inquiry *item);
int inquiry_reply_length(const struct comment *reply);
int inquiry_set_title(char *dest, size_t cap, const char *title);
int inquiry_deliver(int attempts, int limit);

#endif
