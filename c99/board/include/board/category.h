/* category.h - 게시판 분류 (공지, 자유, 질문, 자료실) */
#ifndef BOARD_CATEGORY_H
#define BOARD_CATEGORY_H

#include "board/board.h"

#define CATEGORY_DEFAULT_COUNT 4
// [GoodCode][MEM-10] 기본 분류 표의 크기를 명시
extern const struct category category_defaults[CATEGORY_DEFAULT_COUNT];

board_status category_seed_defaults(struct board_store *store);
struct category *category_find(const struct board_store *store, long id);
struct category *category_find_code(const struct board_store *store, const char *code);
int category_can_write(const struct category *category, member_role role);
size_t category_list_sorted(const struct board_store *store, const struct category **out, size_t cap);

#endif
