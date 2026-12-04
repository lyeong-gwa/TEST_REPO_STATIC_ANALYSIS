/* comment.h - 댓글과 한 단계 답글 */
#ifndef BOARD_COMMENT_H
#define BOARD_COMMENT_H

#include <stddef.h>

#include "board/board.h"
#include "board/notify.h"

#define COMMENT_NOTICE_MAX 160

board_status comment_add(struct board_store *store, struct notify_center *center, long post_id, long author_id,
                         long parent_id, const char *content, long *out_id);
board_status comment_delete(struct board_store *store, long actor_id, long comment_id);
struct comment *comment_find(const struct board_store *store, long comment_id);
size_t comment_list(const struct board_store *store, long post_id, const struct comment **out, size_t cap);
const char *comment_author_label(const struct board_store *store, const struct comment *comment);

#endif
