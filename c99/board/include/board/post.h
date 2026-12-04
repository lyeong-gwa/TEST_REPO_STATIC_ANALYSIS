/* post.h - 글 작성/수정/삭제/조회/좋아요/목록 */
#ifndef BOARD_POST_H
#define BOARD_POST_H

#include <stddef.h>

#include "board/board.h"

board_status post_check_content(const char *title, const char *content);
board_status post_create(struct board_store *store, long author_id, const char *category_code, const char *title,
                         const char *content, const char *tags, long *out_id);
board_status post_update(struct board_store *store, long actor_id, long post_id, const char *title, const char *content);
board_status post_delete(struct board_store *store, long actor_id, long post_id);
board_status post_set_hidden(struct board_store *store, long actor_id, long post_id, int hidden);
struct post *post_find(const struct board_store *store, long post_id);
struct post *post_view(struct board_store *store, long post_id);
board_status post_like(struct board_store *store, long post_id, long member_id);
size_t post_list(const struct board_store *store, const struct board_page *page, const char *category_code,
                 const struct post **out, size_t cap, long *total);
size_t post_list_recent(const struct board_store *store, const struct post **out, size_t cap, long *total);
void post_headline(const struct board_store *store, const struct post *post, char *out, size_t cap);

#endif
