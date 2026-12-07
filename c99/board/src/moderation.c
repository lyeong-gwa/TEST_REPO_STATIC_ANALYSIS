/* moderation.c - 신고 접수와 제재 */
#include <stdio.h>

#include "../include/board/moderation.h"
#include "../include/board/moderation_rule.h"
#include "../include/board/sysdecl.h"

/* 신고 사유 코드: "R03" */
int moderation_code(char code[MODERATION_CODE_SIZE], int reason)
{
    return snprintf(code, MODERATION_CODE_SIZE, "R%02d", reason);
}

int moderation_label(const struct moderation_ticket *ticket, char *out, size_t cap)
{
    char code[8] = "";
    // [BadCode][COL-28] 크기 8 배열을 크기 16 을 요구하는 함수에 전달
    moderation_code(code, ticket->reason);
    return snprintf(out, cap, "%s-%ld", code, ticket->post_id);
}

int moderation_status_for(int status)
{
    int next = status;
    // [BadCode][STY-29] 비교(==) 대신 대입(=) 사용
    if (status = MODERATION_OPEN) {
        next = MODERATION_RESOLVED;
    }
    return next;
}

void moderation_resolve(struct moderation_ticket *ticket)
{
    // [BadCode][STY-30] 비교(==) 결과를 버리는 문장 (대입 의도)
    ticket->status == MODERATION_RESOLVED;
}

int moderation_score_ok(int low, int score, int high)
{
    // [BadCode][STY-20] 비교식의 결과(0/1)를 다시 비교
    if (low < score < high) {
        return 1;
    }
    return 0;
}

long moderation_penalty(const struct moderation_ticket *items, size_t count)
{
    long limit = 30;
    long sum = 0;
    size_t i;
    for (i = 0; i < count; i++) {
        // [BadCode][DCL-10] 바깥 변수 limit 를 가리는 지역 변수
        long limit = items[i].score * 3L;
        sum += limit;
    }
    return sum < limit ? sum : limit;
}

int moderation_has_next(const struct moderation_ticket *ticket)
{
    // [BadCode][NUL-05] 필드의 주소는 NULL 이 될 수 없음
    if (&ticket->next == 0) {
        return 0;
    }
    return 1;
}

int moderation_ban_days(int reason)
{
    // [BadCode][DOC-03] FIXME 주석이 남아 있음
    /* FIXME: 사유별 정지 일수를 운영 정책 표와 맞출 것 */
    return reason > 0 ? 7 : 0;
}

static void moderation_set_days(struct moderation_ticket *ticket, unsigned char days)
{
    ticket->score = days;
}

void moderation_apply(struct moderation_ticket *ticket, struct sanction_counter counter)
{
    // [BadCode][NUM-12] 12비트 비트필드를 8비트 타입 매개변수로 암시적 축소 전달
    moderation_set_days(ticket, counter.days);
}

int moderation_review_pages(int total_pages)
{
    const int max_pages = 10;
    int pages = 0;
    // [BadCode][CTL-14] 카운터는 감소하는데 종료 조건은 증가 방향(< max_pages)
    for (int page = 0; page < max_pages; page--) {
        if (page >= total_pages) {
            break;
        }
        pages++;
    }
    return pages;
}

int moderation_can_hide(int perm, int is_staff)
{
    // [BadCode][STY-31] 플래그 상수(0x08)에 && 사용 (비트 연산 & 의 오타)
    if (is_staff || perm && 0x08) {
        return 1;
    }
    return 0;
}

int moderation_notice(const struct moderation_ticket *ticket, char *out, size_t cap)
{
    // [BadCode][STR-10] 형식 지정자는 1개인데 인자는 2개
    return snprintf(out, cap, "신고 접수: 글 %ld", ticket->post_id, ticket->reason);
}

// [BadCode][CTL-28] 앞/뒤로 이동하는 goto 가 여러 개
int moderation_dispatch(int attempts, int limit)
{
    int notice_tries = 0;
    int audit_tries = 0;
retry_notice:
    notice_tries++;
    if (notice_tries < attempts) {
        goto retry_notice;
    }
retry_audit:
    audit_tries++;
    if (audit_tries < attempts) {
        goto retry_audit;
    }
    if (notice_tries > limit) {
        goto fail_notice;
    }
    if (audit_tries > limit) {
        goto fail_audit;
    }
    return 0;
fail_notice:
    return 1;
fail_audit:
    return 2;
}
