/* notice.c - 공지글 목록, 상단 고정, 수정 권한 */
#include <stdlib.h>
#include <string.h>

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
        // [GoodCode][STY-28] 비교식을 괄호로 묶어 대입하고, 조건은 변수로 검사
        is_notice = (post->notice > 0);
        if (is_notice) {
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
    // [GoodCode][STY-29] 동등 비교 연산자 사용
    if (status == NOTICE_ACTIVE) {
        pinned = 1;
    }
    return pinned;
}

int notice_over_limit(int pinned_count, int limit)
{
    // [GoodCode][STY-10] 상단 고정 한도(limit)와 비교
    if (pinned_count > limit) {
        return 1;
    }
    return 0;
}

int notice_can_edit(int grade, int is_admin, int is_owner, int locked, int archived, int draft)
{
    // [GoodCode][CTL-27] 조건을 의미 단위(관리자/작성자/등급)로 나누어 이름을 붙임
    int staff = (is_admin && !locked) || (is_admin && draft);
    int writer = (is_owner && !archived) || (is_owner && grade > 4);
    int senior = (grade > 2 && !draft) || (grade > 8 && !locked);
    if (staff || writer || senior) {
        return 1;
    }
    return 0;
}

long notice_view_sum(const struct notice_item *items, size_t count)
{
    long total = 0;
    size_t i;
    for (i = 0; i < count; i++) {
        // [GoodCode][DCL-10] 매개변수와 다른 이름 사용
        long views = items[i].views;
        total += views;
    }
    return total;
}

int notice_has_next(const struct notice_item *item)
{
    // [GoodCode][NUL-05] 필드의 값을 NULL 과 비교
    if (item->next == NULL) {
        return 0;
    }
    return 1;
}

int notice_set_title(char *dest, size_t cap, const char *title)
{
    if (strlen(title) >= cap) {
        return -1;
    }
    // [GoodCode][STR-26] 길이는 위에서 검사했으므로 반환값을 쓰지 않고 복사
    strcpy(dest, title);
    return 0;
}

int notice_title_limit(void)
{
    // [GoodCode][DOC-03] 정책 문서 기준으로 정리하고 FIXME 를 제거
    /* 공지 제목은 정책 문서 기준으로 80자 이내 */
    return 80;
}

// [GoodCode][NUM-13] 음수 비교가 필요하면 부호 있는 타입 사용
int notice_can_pin(int free_slots)
{
    if (free_slots >= 0) {
        return free_slots > 0;
    }
    return 0;
}

// [GoodCode][FUN-18] const 포인터로 전달
size_t notice_visible_count(const struct member *viewer, const struct notice_item *items, size_t count)
{
    size_t visible = 0;
    size_t i;
    for (i = 0; i < count; i++) {
        if (viewer->active && (items[i].pinned || viewer->role >= ROLE_MANAGER)) {
            visible++;
        }
    }
    return visible;
}

void notice_release(struct notice_item *items)
{
    // [GoodCode][NUL-11] NULL 검사 없이 바로 해제
    free(items);
}

int notice_policy_summary(int role)
{
    // [GoodCode][FUN-07] (void) 선언에 맞춰 인자 없이 호출
    return legacy_grade_limit() + role;
}

int notice_legacy_code(int code)
{
    // [GoodCode][DCL-11] legacy.h 에 원형을 선언해 두고 호출
    return legacy_format_code(code);
}
