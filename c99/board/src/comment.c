/* comment.c - 댓글 등록/삭제/목록, 글쓴이와 원댓글 작성자에게 알림 */
#include <stdarg.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <time.h>

#include "../include/board/comment.h"
#include "../include/board/member.h"
#include "../include/board/post.h"
#include "../include/board/text.h"

#define COMMENT_LABEL_MAX (BOARD_NICKNAME_MAX + BOARD_LOGIN_MAX + 8)

static void comment_format_notice(char *out, size_t cap, const char *fmt, ...)
{
    va_list args;
    // [GoodCode][VAR-04] 문자열 파라미터(fmt)를 va_start 의 기준 인자로 사용
    va_start(args, fmt);
    vsnprintf(out, cap, fmt, args);
    va_end(args);
}

static void notify_comment(struct notify_center *center, const struct board_store *store, const struct post *post,
                           const struct comment *parent, const struct member *author)
{
    char message[COMMENT_NOTICE_MAX] = "";
    if (center == NULL) {
        return;
    }
    if (post->author_id != author->id) {
        comment_format_notice(message, sizeof(message), "%s 님이 '%s' 글에 댓글을 남겼습니다", author->nickname,
                              post->title);
        notify_push(center, post->author_id, NOTIFY_COMMENT, message);
    }
    if (parent != NULL && parent->author_id != author->id && parent->author_id != post->author_id) {
        const struct member *target = member_find(store, parent->author_id);
        if (target != NULL) {
            comment_format_notice(message, sizeof(message), "%s 님이 내 댓글에 답글을 남겼습니다", author->nickname);
            notify_push(center, target->id, NOTIFY_REPLY, message);
        }
    }
}

struct comment *comment_find(const struct board_store *store, long comment_id)
{
    size_t i;
    for (i = 0; i < store->comment_count; i++) {
        if (store->comments[i].id == comment_id) {
            return store->comments + i;
        }
    }
    return NULL;
}

/* parent_id 가 0 이 아니면 같은 글의 최상위 댓글에만 답글을 달 수 있다 */
board_status comment_add(struct board_store *store, struct notify_center *center, long post_id, long author_id,
                         long parent_id, const char *content, long *out_id)
{
    char text[BOARD_COMMENT_MAX + 1] = "";
    const struct post *post = post_find(store, post_id);
    const struct member *author = member_find(store, author_id);
    const struct comment *parent = NULL;
    struct comment *grown = NULL;
    struct comment *comment = NULL;
    size_t parent_index = 0;
    size_t new_cap;
    char *body;
    if (post == NULL || post->status != POST_PUBLISHED) {
        return BOARD_ERR_NOT_FOUND;
    }
    if (author == NULL || !author->active) {
        return BOARD_ERR_FORBIDDEN;
    }
    if (content == NULL || strlen(content) > BOARD_COMMENT_MAX) {
        return BOARD_ERR_INVALID;
    }
    text_copy(text, sizeof(text), content);
    body = text_trim(text);
    if (*body == '\0' || text_find_forbidden(body) != NULL) {
        return BOARD_ERR_INVALID;
    }
    if (parent_id != 0) {
        parent = comment_find(store, parent_id);
        if (parent == NULL || parent->post_id != post_id || parent->parent_id != 0 || parent->deleted) {
            return BOARD_ERR_INVALID;
        }
        parent_index = (size_t)(parent - store->comments);
    }
    new_cap = board_grow_cap(store->comment_cap, store->comment_count + 1);
    grown = realloc(store->comments, new_cap * sizeof(*store->comments));
    if (grown == NULL) {
        return BOARD_ERR_NO_MEMORY;
    }
    if (parent != NULL) {
        parent = &grown[parent_index];
    }
    store->comments = grown;
    store->comment_cap = new_cap;
    comment = &store->comments[store->comment_count++];
    memset(comment, 0, sizeof(*comment));
    comment->id = board_next_id(store);
    comment->post_id = post_id;
    comment->author_id = author_id;
    comment->parent_id = parent_id;
    text_copy(comment->content, sizeof(comment->content), body);
    comment->created_at = time(NULL);
    notify_comment(center, store, post, parent, author);
    if (out_id != NULL) {
        *out_id = comment->id;
    }
    return BOARD_OK;
}

board_status comment_delete(struct board_store *store, long actor_id, long comment_id)
{
    struct comment *comment = comment_find(store, comment_id);
    const struct member *actor = member_find(store, actor_id);
    if (comment == NULL || comment->deleted) {
        return BOARD_ERR_NOT_FOUND;
    }
    if (actor == NULL || (comment->author_id != actor_id && actor->role < ROLE_MANAGER)) {
        return BOARD_ERR_FORBIDDEN;
    }
    comment->deleted = 1;
    return BOARD_OK;
}

/* 최상위 댓글 순서대로, 각 댓글 바로 뒤에 그 답글들 */
size_t comment_list(const struct board_store *store, long post_id, const struct comment **out, size_t cap)
{
    size_t count = 0;
    size_t i;
    size_t j;
    for (i = 0; i < store->comment_count && count < cap; i++) {
        const struct comment *top = &store->comments[i];
        if (top->post_id != post_id || top->parent_id != 0) {
            continue;
        }
        out[count++] = top;
        for (j = i + 1; j < store->comment_count && count < cap; j++) {
            if (store->comments[j].parent_id == top->id) {
                out[count++] = &store->comments[j];
            }
        }
    }
    return count;
}

char *comment_author_label(const struct board_store *store, const struct comment *comment)
{
    char *label = malloc(COMMENT_LABEL_MAX * sizeof(char));
    const struct member *author = member_find(store, comment->author_id);
    if (label == NULL) {
        return NULL;
    }
    if (author == NULL) {
        text_copy(label, COMMENT_LABEL_MAX, "(탈퇴 회원)");
    } else {
        snprintf(label, COMMENT_LABEL_MAX, "%s(%s)", author->nickname, author->login_id);
    }
    // [GoodCode][MEM-08] 동적 할당한 버퍼를 반환 (호출자가 free)
    return label;
}
