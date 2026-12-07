/* audit.c - 감사 로그: 기록, 탭 구분 파일로 일괄 저장, 외부 수집기로 전달 */
#include <stdarg.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/types.h>
#include <sys/wait.h>
#include <unistd.h>

#include "../include/board/audit.h"
#include "../include/board/text.h"

// [GoodCode][PRE-03] defined 는 #if 안에서 defined(이름) 형태로만 사용
#if defined(__linux__)
#define AUDIT_DEFAULT_PATH "/var/log/board/audit.log"
#else
#define AUDIT_DEFAULT_PATH "audit.log"
#endif

void audit_init(struct audit_log *log)
{
    memset(log, 0, sizeof(*log));
    log->next_id = 1;
}

void audit_destroy(struct audit_log *log)
{
    free(log->events);
    memset(log, 0, sizeof(*log));
}

const char *audit_default_path(void)
{
    return AUDIT_DEFAULT_PATH;
}

board_status audit_record(struct audit_log *log, long actor_id, const char *action, const char *target,
                          const char *client_ip)
{
    struct audit_event *grown = NULL;
    struct audit_event *event = NULL;
    size_t new_cap;
    if (log == NULL || action == NULL || action[0] == '\0') {
        return BOARD_ERR_INVALID;
    }
    new_cap = board_grow_cap(log->cap, log->count + 1);
    grown = realloc(log->events, new_cap * sizeof(*log->events));
    if (grown == NULL) {
        return BOARD_ERR_NO_MEMORY;
    }
    log->events = grown;
    log->cap = new_cap;
    event = &log->events[log->count++];
    memset(event, 0, sizeof(*event));
    event->id = log->next_id++;
    event->actor_id = actor_id;
    text_copy(event->action, sizeof(event->action), action);
    if (target != NULL) {
        text_copy(event->target, sizeof(event->target), target);
    }
    if (client_ip != NULL) {
        text_copy(event->client_ip, sizeof(event->client_ip), client_ip);
    }
    event->occurred_at = time(NULL);
    return BOARD_OK;
}

board_status audit_recordf(struct audit_log *log, long actor_id, const char *action, const char *fmt, ...)
{
    char target[AUDIT_TARGET_MAX + 1] = "";
    va_list args;
    va_start(args, fmt);
    vsnprintf(target, sizeof(target), fmt, args);
    va_end(args);
    return audit_record(log, actor_id, action, target, NULL);
}

size_t audit_count_action(const struct audit_log *log, const char *action)
{
    size_t count = 0;
    size_t i;
    for (i = 0; i < log->count; i++) {
        if (strcmp(log->events[i].action, action) == 0) {
            count++;
        }
    }
    return count;
}

/* BOARD_AUDIT_DEBUG 환경 변수가 있을 때만 표준 오류로 추적 메시지 */
static void audit_debugf(const char *fmt, ...)
{
    va_list args;
    if (getenv("BOARD_AUDIT_DEBUG") == NULL) {
        return;
    }
    va_start(args, fmt);
    vfprintf(stderr, fmt, args);
    // [GoodCode][VAR-01] 사용이 끝난 va_list 를 va_end 로 정리
    va_end(args);
}

static void audit_warnf(const char *fmt, ...)
{
    va_list args;
    fputs("[audit] ", stderr);
    // [GoodCode][VAR-03] va_start 는 한 번만 호출
    va_start(args, fmt);
    vfprintf(stderr, fmt, args);
    va_end(args);
}

/* 아직 기록하지 않은 이벤트를 탭 구분 형식으로 파일 끝에 덧붙인다 */
board_status audit_flush(struct audit_log *log, const char *path)
{
    FILE *fp = NULL;
    size_t start;
    size_t i;
    board_status status = BOARD_OK;
    if (log == NULL || path == NULL) {
        return BOARD_ERR_INVALID;
    }
    start = log->flushed;
    fp = fopen(path, "a");
    if (fp == NULL) {
        audit_warnf("cannot open %s\n", path);
        return BOARD_ERR_IO;
    }
    for (i = start; i < log->count; i++) {
        const struct audit_event *event = &log->events[i];
        fprintf(fp, "%ld\t%ld\t%ld\t%s\t%s\t%s\n", event->id, (long)event->occurred_at, event->actor_id,
                event->action, event->target, event->client_ip);
    }
    // [GoodCode][RES-05] 오류 확인은 닫기 전에 하고, 닫은 뒤에는 포인터를 쓰지 않음
    if (ferror(fp)) {
        status = BOARD_ERR_IO;
    }
    if (fclose(fp) != 0) {
        status = BOARD_ERR_IO;
    }
    if (status == BOARD_OK) {
        log->flushed = log->count;
    }
    audit_debugf("audit: %lu events written to %s\n", (unsigned long)(log->count - start), path);
    return status;
}

/* 한 줄을 덧붙이고 파일 전체 줄 수를 돌려준다 (로그 회전 판단용). 실패하면 -1 */
long audit_append_count(const char *path, const char *line)
{
    char buf[BOARD_LINE_MAX] = "";
    long lines = 0;
    size_t n;
    size_t i;
    FILE *fp = fopen(path, "a+");
    if (fp == NULL) {
        return -1;
    }
    fputs(line, fp);
    fputc('\n', fp);
    // [GoodCode][API-12] 읽기 전에 rewind 로 위치를 파일 처음으로 옮김
    rewind(fp);
    while ((n = fread(buf, sizeof(char), sizeof(buf), fp)) > 0) {
        for (i = 0; i < n; i++) {
            if (buf[i] == '\n') {
                lines++;
            }
        }
    }
    fclose(fp);
    return lines;
}

/* command_path 프로그램(로그 수집기)의 표준 입력으로 text 를 넘긴다 */
board_status audit_pipe_to(const char *command_path, const char *text)
{
    // [GoodCode][API-07] pipe 인자는 int[2]
    int fds[2] = { -1, -1 };
    int wait_status = 0;
    size_t len = strlen(text);
    ssize_t written;
    board_status result = BOARD_OK;
    pid_t pid;
    if (pipe(fds) == -1) {
        return BOARD_ERR_IO;
    }
    pid = fork();
    if (pid < 0) {
        close(fds[0]);
        close(fds[1]);
        return BOARD_ERR_IO;
    }
    if (pid == 0) {
        dup2(fds[0], STDIN_FILENO);
        close(fds[0]);
        close(fds[1]);
        execl(command_path, command_path, (char *)NULL);
        _exit(127);
    }
    close(fds[0]);
    written = write(fds[1], text, len);
    if (written < 0 || (size_t)written != len) {
        result = BOARD_ERR_IO;
    }
    close(fds[1]);
    if (waitpid(pid, &wait_status, 0) < 0 || !WIFEXITED(wait_status) || WEXITSTATUS(wait_status) != 0) {
        result = BOARD_ERR_IO;
    }
    return result;
}
