/* category.c - 분류 기본값, 조회, 글쓰기 권한 */
#include <stdlib.h>
#include <string.h>

#include "../include/board/category.h"
#include "../include/board/text.h"

const struct category category_defaults[CATEGORY_DEFAULT_COUNT] = {
    { .code = "notice", .name = "공지사항", .sort_order = 1, .writable = 1, .min_write_role = ROLE_MANAGER },
    { .code = "free", .name = "자유게시판", .sort_order = 2, .writable = 1, .min_write_role = ROLE_USER },
    { .code = "qna", .name = "질문과 답변", .sort_order = 3, .writable = 1, .min_write_role = ROLE_USER },
    { .code = "archive", .name = "지난 자료실", .sort_order = 9, .writable = 0, .min_write_role = ROLE_ADMIN }
};

board_status category_seed_defaults(struct board_store *store)
{
    size_t i;
    size_t new_cap = board_grow_cap(store->category_cap, store->category_count + CATEGORY_DEFAULT_COUNT);
    struct category *grown = realloc(store->categories, new_cap * sizeof(*store->categories));
    if (grown == NULL) {
        return BOARD_ERR_NO_MEMORY;
    }
    store->categories = grown;
    store->category_cap = new_cap;
    for (i = 0; i < CATEGORY_DEFAULT_COUNT; i++) {
        struct category *category = &store->categories[store->category_count++];
        *category = category_defaults[i];
        category->id = board_next_id(store);
    }
    return BOARD_OK;
}

struct category *category_find(const struct board_store *store, long id)
{
    size_t i;
    for (i = 0; i < store->category_count; i++) {
        if (store->categories[i].id == id) {
            return store->categories + i;
        }
    }
    return NULL;
}

struct category *category_find_code(const struct board_store *store, const char *code)
{
    size_t i;
    if (code == NULL) {
        return NULL;
    }
    for (i = 0; i < store->category_count; i++) {
        if (strcmp(store->categories[i].code, code) == 0) {
            return store->categories + i;
        }
    }
    return NULL;
}

int category_can_write(const struct category *category, member_role role)
{
    return category != NULL && category->writable && role >= category->min_write_role;
}

/* 정렬 순서(sort_order) 오름차순으로 out 에 담는다 */
size_t category_list_sorted(const struct board_store *store, const struct category **out, size_t cap)
{
    size_t count = 0;
    size_t i;
    for (i = 0; i < store->category_count && count < cap; i++) {
        size_t j = count;
        const struct category *category = &store->categories[i];
        while (j > 0 && out[j - 1]->sort_order > category->sort_order) {
            out[j] = out[j - 1];
            j--;
        }
        out[j] = category;
        count++;
    }
    return count;
}
