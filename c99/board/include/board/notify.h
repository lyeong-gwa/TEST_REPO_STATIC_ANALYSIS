/* notify.h - 회원 알림 수신함과 외부 메일 발송 */
#ifndef BOARD_NOTIFY_H
#define BOARD_NOTIFY_H

#include <stddef.h>
#include <time.h>

#include "board/board.h"

#define NOTIFY_MESSAGE_MAX 256

typedef enum {
    NOTIFY_COMMENT = 1,
    NOTIFY_REPLY = 2,
    NOTIFY_NOTICE = 3
} notify_type;

struct notification {
    long id;
    long member_id;
    notify_type type;
    char message[NOTIFY_MESSAGE_MAX];
    int read;
    time_t created_at;
};

struct notify_center {
    struct notification *items;
    size_t count;
    size_t cap;
    long next_id;
    char mailer_path[BOARD_PATH_MAX];
};

void notify_init(struct notify_center *center, const char *mailer_path);
void notify_destroy(struct notify_center *center);
board_status notify_push(struct notify_center *center, long member_id, notify_type type, const char *message);
size_t notify_unread_count(const struct notify_center *center, long member_id);
size_t notify_mark_all_read(struct notify_center *center, long member_id);
board_status notify_send_mail(const struct notify_center *center, const char *to, const char *nickname,
                              const char *body);
board_status notify_spool(const char *spool_path, const char *to, const char *body);

#endif
