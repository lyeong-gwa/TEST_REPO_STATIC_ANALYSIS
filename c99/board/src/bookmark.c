/* bookmark.c - 회원별 즐겨찾기 목록 */
#include <stdio.h>
#include <stdlib.h>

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
    // [GoodCode][NUL-11] NULL 검사 없이 바로 해제
    free(list->items);
    bookmark_list_init(list);
}

size_t bookmark_count_flagged(const struct bookmark *items, size_t count)
{
    size_t flagged = 0;
    size_t i;
    int has_flag = 0;
    for (i = 0; i < count; i++) {
        const struct bookmark *item = &items[i];
        // [GoodCode][STY-28] 비교식을 괄호로 묶어 대입하고, 조건은 변수로 검사
        has_flag = (item->flags > 0);
        if (has_flag) {
            flagged += (size_t)has_flag;
        }
    }
    return flagged;
}

int bookmark_has_flag(int flags, int mask)
{
    // [GoodCode][NUM-11] 0 이 아닌지로 검사
    if ((flags & mask) != 0) {
        return 1;
    }
    return 0;
}

int bookmark_page_ok(int first, int page, int last)
{
    // [GoodCode][STY-20] 논리 연산자로 두 범위 조건을 결합
    if (first < page && page < last) {
        return 1;
    }
    return 0;
}

int bookmark_label(const struct bookmark *item, char *out, size_t cap)
{
    int written = 0;
    do {
        if (item == NULL || cap == 0) {
            // [GoodCode][CTL-09] 한 번만 도는 블록이므로 break 로 빠져나감
            break;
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
        // [GoodCode][DCL-10] 바깥 변수와 다른 이름 사용
        long weight = items[i].flags * 2L;
        sum += weight;
    }
    return sum < limit ? sum : limit;
}

int bookmark_trim(struct bookmark_list *list, int limit)
{
    // [GoodCode][BLK-04] 한도를 넘으면 목록을 한도까지 줄임
    if ((int)list->count > limit) {
        list->count = (size_t)limit;
    }
    return (int)list->count;
}

static void bookmark_set_rank(struct bookmark *item, unsigned char rank)
{
    item->rank = rank;
}

void bookmark_apply_counter(struct bookmark *item, struct bookmark_counter counter)
{
    // [GoodCode][NUM-12] 명시적 형변환으로 의도를 표현
    bookmark_set_rank(item, (unsigned char)(counter.views & 0xFFu));
}

int bookmark_can_remove(int perm, int is_owner)
{
    // [GoodCode][STY-31] 비트 연산자 & 로 삭제 권한 비트 검사
    if (is_owner || (perm & 0x04)) {
        return 1;
    }
    return 0;
}

int bookmark_describe(const struct bookmark *item, char *out, size_t cap)
{
    // [GoodCode][STR-10] 지정자와 인자 개수를 일치
    return snprintf(out, cap, "즐겨찾기 글 %ld", item->post_id);
}

int bookmark_page_size(int page)
{
    int limit;
    // [GoodCode][FUN-07] (void) 선언에 맞춰 인자 없이 호출
    limit = legacy_page_limit();
    return page > 0 ? limit : 0;
}

int bookmark_encode(int flags)
{
    // [GoodCode][DCL-11] legacy.h 에 원형을 선언해 두고 호출
    return legacy_encode_flags(flags);
}
