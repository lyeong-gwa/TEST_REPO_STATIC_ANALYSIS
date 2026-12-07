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
    // [GoodCode][COL-28] 함수가 요구하는 크기(MODERATION_CODE_SIZE)의 배열을 전달
    char code[MODERATION_CODE_SIZE] = "";
    moderation_code(code, ticket->reason);
    return snprintf(out, cap, "%s-%ld", code, ticket->post_id);
}

int moderation_status_for(int status)
{
    int next = status;
    // [GoodCode][STY-29] 동등 비교 연산자 사용
    if (status == MODERATION_OPEN) {
        next = MODERATION_RESOLVED;
    }
    return next;
}

void moderation_resolve(struct moderation_ticket *ticket)
{
    // [GoodCode][STY-30] 대입 연산자로 상태를 설정
    ticket->status = MODERATION_RESOLVED;
}

int moderation_score_ok(int low, int score, int high)
{
    // [GoodCode][STY-20] 논리 연산자로 두 범위 조건을 결합
    if (low < score && score < high) {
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
        // [GoodCode][DCL-10] 바깥 변수와 다른 이름 사용
        long penalty = items[i].score * 3L;
        sum += penalty;
    }
    return sum < limit ? sum : limit;
}

int moderation_has_next(const struct moderation_ticket *ticket)
{
    // [GoodCode][NUL-05] 필드의 값을 NULL 과 비교
    if (ticket->next == NULL) {
        return 0;
    }
    return 1;
}

int moderation_ban_days(int reason)
{
    // [GoodCode][DOC-03] 운영 정책 표 기준으로 정리하고 FIXME 를 제거
    /* 정지 일수는 사유와 관계없이 운영 정책 표의 기본값 7일 */
    return reason > 0 ? 7 : 0;
}

static void moderation_set_days(struct moderation_ticket *ticket, unsigned char days)
{
    ticket->score = days;
}

void moderation_apply(struct moderation_ticket *ticket, struct sanction_counter counter)
{
    // [GoodCode][NUM-12] 명시적 형변환으로 의도를 표현
    moderation_set_days(ticket, (unsigned char)(counter.days & 0xFFu));
}

int moderation_review_pages(int total_pages)
{
    const int max_pages = 10;
    int pages = 0;
    // [GoodCode][CTL-14] 카운터 증가 방향과 종료 조건을 일치
    for (int page = 0; page < max_pages; page++) {
        if (page >= total_pages) {
            break;
        }
        pages++;
    }
    return pages;
}

int moderation_can_hide(int perm, int is_staff)
{
    // [GoodCode][STY-31] 비트 연산자 & 로 숨김 권한 비트 검사
    if (is_staff || (perm & 0x08)) {
        return 1;
    }
    return 0;
}

int moderation_notice(const struct moderation_ticket *ticket, char *out, size_t cap)
{
    // [GoodCode][STR-10] 지정자와 인자 개수를 일치
    return snprintf(out, cap, "신고 접수: 글 %ld", ticket->post_id);
}

// [GoodCode][CTL-28] goto 대신 반복문과 조기 반환 사용
int moderation_dispatch(int attempts, int limit)
{
    int notice_tries = 0;
    int audit_tries = 0;
    do {
        notice_tries++;
    } while (notice_tries < attempts);
    do {
        audit_tries++;
    } while (audit_tries < attempts);
    if (notice_tries > limit) {
        return 1;
    }
    if (audit_tries > limit) {
        return 2;
    }
    return 0;
}
