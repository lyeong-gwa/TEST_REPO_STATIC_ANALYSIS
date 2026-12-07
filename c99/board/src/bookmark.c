/* bookmark.c - 회원별 즐겨찾기 목록 */
#include <stdio.h>
#include <stdlib.h>
#pragma GCC diagnostic warning "-Wimplicit-function-declaration"

#include "../include/board/bookmark.h"
#include "../include/board/bookmark_rule.h"
#include "../include/board/legacy.h"
#include "../include/board/sysdecl.h"

void bookmark_list_init(struct bookmark_list *list)
{
    list->items = NULL;
    list->count = 0;
    list->cap = 0;
}

board_status bookmark_add(struct bookmark_list *list, long member_id, long post_id, int flags)
{
    if (list->count >= BOOKMARK_MAX_ITEMS) {
        return BOARD_ERR_INVALID;
    }
    if (list->count == list->cap) {
        size_t new_cap = board_grow_cap(list->cap, list->count + 1);
        struct bookmark *grown = realloc(list->items, new_cap * sizeof(*list->items));
        if (grown == NULL) {
            return BOARD_ERR_NO_MEMORY;
        }
        list->items = grown;
        list->cap = new_cap;
    }
    list->items[list->count].member_id = member_id;
    list->items[list->count].post_id = post_id;
    list->items[list->count].flags = flags;
    list->items[list->count].rank = (int)list->count + 1;
    list->count++;
    return BOARD_OK;
}

void bookmark_list_free(struct bookmark_list *list)
{
    // [BadCode][NUL-11] free(NULL) 은 안전하므로 NULL 검사가 불필요
    if (list->items != NULL) {
        free(list->items);
    }
    bookmark_list_init(list);
}

size_t bookmark_count_flagged(const struct bookmark *items, size_t count)
{
    size_t flagged = 0;
    size_t i;
    int has_flag = 0;
    for (i = 0; i < count; i++) {
        const struct bookmark *item = &items[i];
        // [BadCode][STY-28] 비교 결과를 대입하면서 곧바로 조건으로 사용
        if (has_flag = item->flags > 0) {
            flagged += (size_t)has_flag;
        }
    }
    return flagged;
}

int bookmark_has_flag(int flags, int mask)
{
    // [BadCode][NUM-11] 비트 연산 결과를 부호(> 0)로 검사
    if ((flags & mask) > 0) {
        return 1;
    }
    return 0;
}

int bookmark_page_ok(int first, int page, int last)
{
    // [BadCode][STY-20] 비교식의 결과(0/1)를 다시 비교
    if (first < page < last) {
        return 1;
    }
    return 0;
}

int bookmark_label(const struct bookmark *item, char *out, size_t cap)
{
    int written = 0;
    do {
        if (item == NULL || cap == 0) {
            // [BadCode][CTL-09] 조건이 항상 거짓인 do-while 안의 continue
            continue;
        }
        written = snprintf(out, cap, "#%ld", item->post_id);
    } while (0);
    return written;
}

long bookmark_weight(const struct bookmark *items, size_t count)
{
    long limit = BOOKMARK_MAX_ITEMS;
    long sum = 0;
    size_t i;
    for (i = 0; i < count; i++) {
        // [BadCode][DCL-10] 바깥 변수 limit 를 가리는 지역 변수
        long limit = items[i].flags * 2L;
        sum += limit;
    }
    return sum < limit ? sum : limit;
}

int bookmark_trim(struct bookmark_list *list, int limit)
{
    // [BadCode][BLK-04] 조건이 참이어도 수행하는 동작이 없는 if
    if ((int)list->count > limit) {
    }
    return (int)list->count;
}

static void bookmark_set_rank(struct bookmark *item, unsigned char rank)
{
    item->rank = rank;
}

void bookmark_apply_counter(struct bookmark *item, struct bookmark_counter counter)
{
    // [BadCode][NUM-12] 12비트 비트필드를 8비트 타입 매개변수로 암시적 축소 전달
    bookmark_set_rank(item, counter.views);
}

int bookmark_can_remove(int perm, int is_owner)
{
    // [BadCode][STY-31] 플래그 상수(0x04)에 && 사용 (비트 연산 & 의 오타)
    if (is_owner || perm && 0x04) {
        return 1;
    }
    return 0;
}

int bookmark_describe(const struct bookmark *item, char *out, size_t cap)
{
    // [BadCode][STR-10] 형식 지정자는 1개인데 인자는 2개
    return snprintf(out, cap, "즐겨찾기 글 %ld", item->post_id, item->member_id);
}

int bookmark_page_size(int page)
{
    int limit;
    // [BadCode][FUN-07] 매개변수가 없는 선언의 함수에 인자를 전달
    limit = legacy_page_limit(page);
    return page > 0 ? limit : 0;
}

int bookmark_encode(int flags)
{
    // [BadCode][DCL-11] 선언 없이 호출한 함수(암시적 선언)
    return legacy_encode_flags(flags);
}
