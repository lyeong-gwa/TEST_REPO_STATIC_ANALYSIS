/* audit.h - 관리자 작업 감사 로그 (메모리에 모았다가 파일로 일괄 기록) */
#ifndef BOARD_AUDIT_H
#define BOARD_AUDIT_H

#include <stddef.h>
#include <time.h>

#include "board/board.h"

#define AUDIT_ACTION_MAX 30
#define AUDIT_TARGET_MAX 100
#define AUDIT_IP_MAX 45

struct audit_event {
    long id;
    long actor_id;
    char action[AUDIT_ACTION_MAX + 1];
    char target[AUDIT_TARGET_MAX + 1];
    char client_ip[AUDIT_IP_MAX + 1];
    time_t occurred_at;
};

struct audit_log {
    struct audit_event *events;
    size_t count;
    size_t cap;
    size_t flushed;
    long next_id;
};

void audit_init(struct audit_log *log);
void audit_destroy(struct audit_log *log);
board_status audit_record(struct audit_log *log, long actor_id, const char *action, const char *target,
                          const char *client_ip);
board_status audit_recordf(struct audit_log *log, long actor_id, const char *action, const char *fmt, ...);
size_t audit_count_action(const struct audit_log *log, const char *action);
board_status audit_flush(struct audit_log *log, const char *path);
long audit_append_count(const char *path, const char *line);
board_status audit_pipe_to(const char *command_path, const char *text);
const char *audit_default_path(void);

#endif
