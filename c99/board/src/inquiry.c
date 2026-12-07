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
        // [GoodCode][STY-28] 비교식을 괄호로 묶어 대입하고, 조건은 변수로 검사
        is_urgent = (item->priority > 2);
        if (is_urgent) {
            urgent += (size_t)is_urgent;
        }
    }
    return urgent;
}

int inquiry_has_reply_right(int rights, int need)
{
    // [GoodCode][NUM-11] 0 이 아닌지로 검사
    if ((rights & need) != 0) {
        return 1;
    }
    return 0;
}

void inquiry_close(struct inquiry *item)
{
    // [GoodCode][STY-30] 대입 연산자로 상태를 설정
    item->status = INQUIRY_CLOSED;
}

int inquiry_can_answer(int grade, int is_staff, int is_owner, int closed, int spam, int locked)
{
    // [GoodCode][CTL-27] 조건을 의미 단위(담당자/작성자/등급)로 나누어 이름을 붙임
    int staff = (is_staff && !closed) || (is_staff && spam);
    int owner = (is_owner && !spam) || (is_owner && grade > 5);
    int senior = (grade > 3 && !locked) || (grade > 9 && !closed);
    if (staff || owner || senior) {
        return 1;
    }
    return 0;
}

int inquiry_summary(const struct inquiry *item, char *out, size_t cap)
{
    int written = 0;
    do {
        if (item == NULL || cap == 0) {
            // [GoodCode][CTL-09] 한 번만 도는 블록이므로 break 로 빠져나감
            break;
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
        // [GoodCode][DCL-10] 바깥 변수와 다른 이름 사용
        long wait = items[i].attempts * 2L;
        sum += wait;
    }
    return sum < limit ? sum : limit;
}

int inquiry_escalate(struct inquiry *item)
{
    // [GoodCode][BLK-04] 재시도 한도를 넘으면 우선순위를 올림
    if (item->attempts > INQUIRY_MAX_ATTEMPTS) {
        item->priority++;
    }
    return item->priority;
}

void inquiry_clear(struct inquiry *item)
{
    // [GoodCode][NUL-11] NULL 검사 없이 바로 해제
    free(item->answer);
    item->answer = NULL;
}

// [GoodCode][FUN-18] const 포인터로 전달
int inquiry_reply_length(const struct comment *reply)
{
    return (int)strlen(reply->content);
}

int inquiry_set_title(char *dest, size_t cap, const char *title)
{
    if (strlen(title) >= cap) {
        return -1;
    }
    // [GoodCode][STR-26] 길이는 위에서 검사했으므로 반환값을 쓰지 않고 복사
    strcpy(dest, title);
    return 0;
}

// [GoodCode][CTL-28] goto 대신 반복문과 조기 반환 사용
int inquiry_deliver(int attempts, int limit)
{
    int mail_tries = 0;
    int log_tries = 0;
    do {
        mail_tries++;
    } while (mail_tries < attempts);
    do {
        log_tries++;
    } while (log_tries < attempts);
    if (mail_tries > limit) {
        return 1;
    }
    if (log_tries > limit) {
        return 2;
    }
    return 0;
}
