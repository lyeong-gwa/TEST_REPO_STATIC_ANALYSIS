/* notify.c - 알림 수신함(메모리)과 sendmail 호환 프로그램으로의 메일 발송 */
#include <stdarg.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/types.h>
#include <sys/wait.h>
#include <time.h>
// [GoodCode][PRE-01] #include 는 모두 파일 첫머리, 코드보다 앞에 둔다
#include <unistd.h>

#include "../include/board/notify.h"
#include "../include/board/text.h"

#define NOTIFY_SUBJECT_MAX 120

void notify_init(struct notify_center *center, const char *mailer_path)
{
    memset(center, 0, sizeof(*center));
    center->next_id = 1;
    text_copy(center->mailer_path, sizeof(center->mailer_path), mailer_path);
}

void notify_destroy(struct notify_center *center)
{
    free(center->items);
    memset(center, 0, sizeof(*center));
}

board_status notify_push(struct notify_center *center, long member_id, notify_type type, const char *message)
{
    struct notification *grown = NULL;
    struct notification *item = NULL;
    board_status status = BOARD_OK;
    size_t len;
    size_t new_cap;
    char *text = NULL;
    if (center == NULL || message == NULL) {
        return BOARD_ERR_INVALID;
    }
    len = strlen(message);
    text = malloc((len + 1) * sizeof(char));
    if (text == NULL) {
        return BOARD_ERR_NO_MEMORY;
    }
    memcpy(text, message, (len + 1) * sizeof(char));
    new_cap = board_grow_cap(center->cap, center->count + 1);
    grown = realloc(center->items, new_cap * sizeof(*center->items));
    if (grown == NULL) {
        status = BOARD_ERR_NO_MEMORY;
    } else {
        center->items = grown;
        center->cap = new_cap;
        item = &center->items[center->count++];
        memset(item, 0, sizeof(*item));
        item->id = center->next_id++;
        item->member_id = member_id;
        item->type = type;
        text_copy(item->message, sizeof(item->message), text_trim(text));
        item->created_at = time(NULL);
    }
    // [GoodCode][MEM-09] 임시 버퍼를 free 로 해제
    free(text);
    return status;
}

size_t notify_unread_count(const struct notify_center *center, long member_id)
{
    size_t count = 0;
    size_t i;
    for (i = 0; i < center->count; i++) {
        if (center->items[i].member_id == member_id && !center->items[i].read) {
            count++;
        }
    }
    return count;
}

size_t notify_mark_all_read(struct notify_center *center, long member_id)
{
    size_t changed = 0;
    size_t i;
    for (i = 0; i < center->count; i++) {
        if (center->items[i].member_id == member_id && !center->items[i].read) {
            center->items[i].read = 1;
            changed++;
        }
    }
    return changed;
}

static int notify_formatf(char *out, size_t cap, const char *fmt, ...)
{
    va_list args;
    int written;
    va_start(args, fmt);
    written = vsnprintf(out, cap, fmt, args);
    // [GoodCode][VAR-01] 반환 전에 va_end 호출
    va_end(args);
    return written;
}

/* 스풀 파일에 메시지를 덧붙여 둔다 (메일 프로그램이 없을 때 나중에 다시 보냄) */
board_status notify_spool(const char *spool_path, const char *to, const char *body)
{
    board_status status = BOARD_OK;
    // [GoodCode][API-13] 덧붙여 쓸 파일은 추가 모드("a")로 연다
    FILE *fp = fopen(spool_path, "a");
    if (fp == NULL) {
        return BOARD_ERR_IO;
    }
    fprintf(fp, "To: %s\n%s\n.\n", to, body);
    if (fclose(fp) != 0) {
        status = BOARD_ERR_IO;
    }
    return status;
}

/* mailer_path 프로그램(sendmail -t 호환)의 표준 입력으로 메일을 넘긴다 */
board_status notify_send_mail(const struct notify_center *center, const char *to, const char *nickname,
                              const char *body)
{
    char subject[NOTIFY_SUBJECT_MAX] = "";
    // [GoodCode][API-07] pipe 용 배열은 읽기/쓰기 2칸
    int fds[2] = { -1, -1 };
    int wait_status = 0;
    board_status result = BOARD_OK;
    FILE *out = NULL;
    pid_t pid;
    notify_formatf(subject, sizeof(subject), "[게시판] %s 님께 새 알림이 있습니다", nickname);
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
        execl(center->mailer_path, center->mailer_path, "-t", (char *)NULL);
        _exit(127);
    }
    close(fds[0]);
    out = fdopen(fds[1], "w");
    if (out == NULL) {
        close(fds[1]);
        result = BOARD_ERR_IO;
    } else {
        fprintf(out, "To: %s\nSubject: %s\n\n%s\n", to, subject, body);
        if (fclose(out) != 0) {
            result = BOARD_ERR_IO;
        }
    }
    if (waitpid(pid, &wait_status, 0) < 0 || !WIFEXITED(wait_status) || WEXITSTATUS(wait_status) != 0) {
        result = BOARD_ERR_IO;
    }
    return result;
}
