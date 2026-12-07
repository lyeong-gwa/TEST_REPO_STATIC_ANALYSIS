/* inquiry.c - 1:1 문의 접수, 답변 권한, 재전송 */
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#include "../include/board/inquiry.h"
#include "../include/board/inquiry_rule.h"
#include "../include/board/sysdecl.h"

size_t inquiry_count_urgent(const struct inquiry *items, size_t count)
{
    size_t urgent = 0;
    size_t i;
    int is_urgent = 0;
    for (i = 0; i < count; i++) {
        const struct inquiry *item = &items[i];
        // [BadCode][STY-28] 비교 결과를 대입하면서 곧바로 조건으로 사용
        if (is_urgent = item->priority > 2) {
            urgent += (size_t)is_urgent;
        }
    }
    return urgent;
}

int inquiry_has_reply_right(int rights, int need)
{
    // [BadCode][NUM-11] 비트 연산 결과를 부호(> 0)로 검사
    if ((rights & need) > 0) {
        return 1;
    }
    return 0;
}

void inquiry_close(struct inquiry *item)
{
    // [BadCode][STY-30] 비교(==) 결과를 버리는 문장 (대입 의도)
    item->status == INQUIRY_CLOSED;
}

int inquiry_can_answer(int grade, int is_staff, int is_owner, int closed, int spam, int locked)
{
    // [BadCode][CTL-27] 논리 연산자가 6개를 넘는 복잡한 조건식
    if ((is_staff && !closed) || (is_owner && !spam) || (grade > 3 && !locked)
        || (is_staff && spam) || (is_owner && grade > 5) || (grade > 9 && !closed)) {
        return 1;
    }
    return 0;
}

int inquiry_summary(const struct inquiry *item, char *out, size_t cap)
{
    int written = 0;
    do {
        if (item == NULL || cap == 0) {
            // [BadCode][CTL-09] 조건이 항상 거짓인 do-while 안의 continue
            continue;
        }
        written = snprintf(out, cap, "[문의 %ld] %s", item->id, item->title);
    } while (0);
    return written;
}

long inquiry_total_wait(const struct inquiry *items, size_t count)
{
    long limit = 30;
    long sum = 0;
    size_t i;
    for (i = 0; i < count; i++) {
        // [BadCode][DCL-10] 바깥 변수 limit 를 가리는 지역 변수
        long limit = items[i].attempts * 2L;
        sum += limit;
    }
    return sum < limit ? sum : limit;
}

int inquiry_escalate(struct inquiry *item)
{
    // [BadCode][BLK-04] 조건이 참이어도 수행하는 동작이 없는 if
    if (item->attempts > INQUIRY_MAX_ATTEMPTS) {
    }
    return item->priority;
}

void inquiry_clear(struct inquiry *item)
{
    // [BadCode][NUL-11] free(NULL) 은 안전하므로 NULL 검사가 불필요
    if (item->answer != NULL) {
        free(item->answer);
    }
    item->answer = NULL;
}

// [BadCode][FUN-18] 큰 구조체(struct comment)를 값으로 전달
int inquiry_reply_length(struct comment reply)
{
    return (int)strlen(reply.content);
}

int inquiry_set_title(char *dest, size_t cap, const char *title)
{
    if (strlen(title) >= cap) {
        return -1;
    }
    // [BadCode][STR-26] strcpy 의 반환값(dest)을 성공 여부로 사용
    if (!strcpy(dest, title)) {
        return -1;
    }
    return 0;
}

// [BadCode][CTL-28] 앞/뒤로 이동하는 goto 가 여러 개
int inquiry_deliver(int attempts, int limit)
{
    int mail_tries = 0;
    int log_tries = 0;
retry_mail:
    mail_tries++;
    if (mail_tries < attempts) {
        goto retry_mail;
    }
retry_log:
    log_tries++;
    if (log_tries < attempts) {
        goto retry_log;
    }
    if (mail_tries > limit) {
        goto fail_mail;
    }
    if (log_tries > limit) {
        goto fail_log;
    }
    return 0;
fail_mail:
    return 1;
fail_log:
    return 2;
}
