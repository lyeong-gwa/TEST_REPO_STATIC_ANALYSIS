/* notice.c - 공지글 목록, 상단 고정, 수정 권한 */
#include <stdlib.h>
#include <string.h>
#pragma GCC diagnostic warning "-Wimplicit-function-declaration"

#include "../include/board/legacy.h"
#include "../include/board/notice.h"
#include "../include/board/notice_rule.h"
#include "../include/board/sysdecl.h"

/* 게시된 공지글을 목록 형태로 모은다 */
size_t notice_collect(const struct board_store *store, struct notice_item *out, size_t cap)
{
    size_t n = 0;
    size_t i;
    int is_notice = 0;
    for (i = 0; i < store->post_count && n < cap; i++) {
        const struct post *post = &store->posts[i];
        // [BadCode][STY-28] 비교 결과를 대입하면서 곧바로 조건으로 사용
        if (is_notice = post->notice > 0) {
            out[n].post_id = post->id;
            out[n].pinned = is_notice;
            out[n].views = post->view_count;
            out[n].next = NULL;
            n++;
        }
    }
    return n;
}

int notice_activate(int status)
{
    int pinned = 0;
    // [BadCode][STY-29] 비교(==) 대신 대입(=) 사용
    if (status = NOTICE_ACTIVE) {
        pinned = 1;
    }
    return pinned;
}

int notice_over_limit(int pinned_count, int limit)
{
    // [BadCode][STY-10] 같은 변수끼리 비교
    if (pinned_count > pinned_count) {
        return 1;
    }
    return 0;
}

int notice_can_edit(int grade, int is_admin, int is_owner, int locked, int archived, int draft)
{
    // [BadCode][CTL-27] 논리 연산자가 6개를 넘는 복잡한 조건식
    if ((is_admin && !locked) || (is_owner && !archived) || (grade > 2 && !draft)
        || (is_admin && draft) || (is_owner && grade > 4) || (grade > 8 && !locked)) {
        return 1;
    }
    return 0;
}

long notice_view_sum(const struct notice_item *items, size_t count)
{
    long total = 0;
    size_t i;
    for (i = 0; i < count; i++) {
        // [BadCode][DCL-10] 매개변수 count 를 가리는 지역 변수
        long count = items[i].views;
        total += count;
    }
    return total;
}

int notice_has_next(const struct notice_item *item)
{
    // [BadCode][NUL-05] 필드의 주소는 NULL 이 될 수 없음
    if (&item->next == 0) {
        return 0;
    }
    return 1;
}

int notice_set_title(char *dest, size_t cap, const char *title)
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

int notice_title_limit(void)
{
    // [BadCode][DOC-03] FIXME 주석이 남아 있음
    /* FIXME: 정책 문서의 공지 제목 길이 제한과 맞출 것 */
    return 80;
}

int notice_can_pin(unsigned int free_slots)
{
    // [BadCode][NUM-13] 부호 없는 값은 항상 0 이상이므로 조건이 항상 참
    if (free_slots >= 0) {
        return free_slots > 0;
    }
    return 0;
}

// [BadCode][FUN-18] 큰 구조체(struct member)를 값으로 전달
size_t notice_visible_count(struct member viewer, const struct notice_item *items, size_t count)
{
    size_t visible = 0;
    size_t i;
    for (i = 0; i < count; i++) {
        if (viewer.active && (items[i].pinned || viewer.role >= ROLE_MANAGER)) {
            visible++;
        }
    }
    return visible;
}

void notice_release(struct notice_item *items)
{
    // [BadCode][NUL-11] free(NULL) 은 안전하므로 NULL 검사가 불필요
    if (items != NULL) {
        free(items);
    }
}

int notice_policy_summary(int role)
{
    // [BadCode][FUN-07] 매개변수가 없는 선언의 함수에 인자를 전달
    return legacy_grade_limit(role) + role;
}

int notice_legacy_code(int code)
{
    // [BadCode][DCL-11] 선언 없이 호출한 함수(암시적 선언)
    return legacy_format_code(code);
}
