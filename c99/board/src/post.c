/* post.c - 글 업무 로직과 내용 정책(길이, 금칙어, 링크 수, HTML 태그 제거) */
#include <stdlib.h>
#include <string.h>
#include <time.h>

#include "../include/board/category.h"
#include "../include/board/member.h"
#include "../include/board/post.h"
#include "../include/board/text.h"

board_status post_check_content(const char *title, const char *content)
{
    size_t title_chars;
    size_t content_len;
    if (title == NULL || content == NULL) {
        return BOARD_ERR_INVALID;
    }
    title_chars = text_char_count(title);
    content_len = strlen(content);
    if (title_chars == 0 || strlen(title) > BOARD_TITLE_MAX || content_len == 0 || content_len > BOARD_CONTENT_MAX) {
        return BOARD_ERR_INVALID;
    }
    if (text_find_forbidden(title) != NULL || text_find_forbidden(content) != NULL) {
        return BOARD_ERR_INVALID;
    }
    if (text_count_links(content) > BOARD_MAX_LINKS) {
        return BOARD_ERR_INVALID;
    }
    return BOARD_OK;
}

static int tag_seen(const char *list, const char *tag)
{
    size_t tag_len = strlen(tag);
    const char *p = list;
    while (*p != '\0') {
        size_t len = strcspn(p, ",");
        if (len == tag_len && strncmp(p, tag, len) == 0) {
            return 1;
        }
        p += len;
        if (*p == ',') {
            p++;
        }
    }
    return 0;
}

/* "Java, c ,java,," -> "java,c" (공백 제거, 소문자, 중복/빈 태그 제거) */
static void normalize_tags(char *dst, size_t cap, const char *raw)
{
    char *copy = NULL;
    char *token;
    size_t used = 0;
    dst[0] = '\0';
    if (raw == NULL) {
        return;
    }
    // [BadCode][MEM-05] strdup 결과를 free 하지 않음
    copy = strdup(raw);
    if (copy == NULL) {
        return;
    }
    for (token = strtok(copy, ","); token != NULL; token = strtok(NULL, ",")) {
        char *tag = text_trim(token);
        size_t len = strlen(tag);
        text_lower(tag, len + 1, tag);
        if (len == 0 || tag_seen(dst, tag) || used + len + 2 > cap) {
            continue;
        }
        if (used > 0) {
            dst[used++] = ',';
        }
        memcpy(dst + used, tag, len + 1);
        used += len;
    }
}

static char *clean_content(const char *content)
{
    size_t len = strlen(content);
    char *clean = malloc((len + 1) * sizeof(char));
    if (clean != NULL) {
        text_strip_tags(clean, len + 1, content);
    }
    return clean;
}

board_status post_create(struct board_store *store, long author_id, const char *category_code, const char *title,
                         const char *content, const char *tags, long *out_id)
{
    const struct member *author = member_find(store, author_id);
    const struct category *category = category_find_code(store, category_code);
    struct post *grown = NULL;
    struct post *post = NULL;
    char *body = NULL;
    size_t new_cap;
    board_status status = post_check_content(title, content);
    if (status != BOARD_OK) {
        return status;
    }
    if (author == NULL || !author->active) {
        return BOARD_ERR_FORBIDDEN;
    }
    if (category == NULL) {
        return BOARD_ERR_NOT_FOUND;
    }
    if (!category_can_write(category, author->role)) {
        return BOARD_ERR_FORBIDDEN;
    }
    body = clean_content(content);
    if (body == NULL) {
        return BOARD_ERR_NO_MEMORY;
    }
    new_cap = board_grow_cap(store->post_cap, store->post_count + 1);
    grown = realloc(store->posts, new_cap * sizeof(*store->posts));
    if (grown == NULL) {
        free(body);
        return BOARD_ERR_NO_MEMORY;
    }
    store->posts = grown;
    store->post_cap = new_cap;
    post = &store->posts[store->post_count++];
    memset(post, 0, sizeof(*post));
    post->id = board_next_id(store);
    post->category_id = category->id;
    post->author_id = author_id;
    text_strip_tags(post->title, sizeof(post->title), title);
    post->content = body;
    post->status = POST_PUBLISHED;
    post->notice = category->min_write_role >= ROLE_MANAGER;
    normalize_tags(post->tags, sizeof(post->tags), tags);
    post->created_at = time(NULL);
    post->updated_at = post->created_at;
    if (out_id != NULL) {
        *out_id = post->id;
    }
    return BOARD_OK;
}

struct post *post_find(const struct board_store *store, long post_id)
{
    size_t i;
    for (i = 0; i < store->post_count; i++) {
        if (store->posts[i].id == post_id) {
            return store->posts + i;
        }
    }
    return NULL;
}

static int can_moderate(const struct member *actor)
{
    return actor != NULL && actor->active && actor->role >= ROLE_MANAGER;
}

board_status post_update(struct board_store *store, long actor_id, long post_id, const char *title, const char *content)
{
    struct post *post = post_find(store, post_id);
    char *body = NULL;
    board_status status = post_check_content(title, content);
    if (status != BOARD_OK) {
        return status;
    }
    if (post == NULL || post->status == POST_DELETED) {
        return BOARD_ERR_NOT_FOUND;
    }
    if (post->author_id != actor_id) {
        return BOARD_ERR_FORBIDDEN;
    }
    body = clean_content(content);
    if (body == NULL) {
        return BOARD_ERR_NO_MEMORY;
    }
    free(post->content);
    post->content = body;
    text_strip_tags(post->title, sizeof(post->title), title);
    post->updated_at = time(NULL);
    return BOARD_OK;
}

/* 작성자나 매니저 이상만 삭제한다. 실제로 지우지 않고 상태만 바꾼다. */
board_status post_delete(struct board_store *store, long actor_id, long post_id)
{
    struct post *post = post_find(store, post_id);
    const struct member *actor = member_find(store, actor_id);
    if (post == NULL || post->status == POST_DELETED) {
        return BOARD_ERR_NOT_FOUND;
    }
    if (post->author_id != actor_id && !can_moderate(actor)) {
        return BOARD_ERR_FORBIDDEN;
    }
    post->status = POST_DELETED;
    post->updated_at = time(NULL);
    return BOARD_OK;
}

board_status post_set_hidden(struct board_store *store, long actor_id, long post_id, int hidden)
{
    struct post *post = post_find(store, post_id);
    if (post == NULL || post->status == POST_DELETED) {
        return BOARD_ERR_NOT_FOUND;
    }
    if (!can_moderate(member_find(store, actor_id))) {
        return BOARD_ERR_FORBIDDEN;
    }
    post->status = POST_PUBLISHED;
    if (hidden) {
        post->status = POST_HIDDEN;
    }
    return BOARD_OK;
}

/* 공개된 글만 보여 주고 조회수를 올린다 */
struct post *post_view(struct board_store *store, long post_id)
{
    struct post *post = post_find(store, post_id);
    if (post == NULL || post->status != POST_PUBLISHED) {
        return NULL;
    }
    post->view_count++;
    return post;
}

board_status post_like(struct board_store *store, long post_id, long member_id)
{
    struct post *post = post_find(store, post_id);
    struct post_like *grown = NULL;
    size_t new_cap;
    size_t i;
    if (!BOARD_FEATURE_ON(BOARD_ENABLE_LIKES)) {
        return BOARD_ERR_FORBIDDEN;
    }
    if (post == NULL || post->status != POST_PUBLISHED || member_find(store, member_id) == NULL) {
        return BOARD_ERR_NOT_FOUND;
    }
    for (i = 0; i < store->like_count; i++) {
        if (store->likes[i].post_id == post_id && store->likes[i].member_id == member_id) {
            return BOARD_ERR_DUPLICATE;
        }
    }
    new_cap = board_grow_cap(store->like_cap, store->like_count + 1);
    grown = realloc(store->likes, new_cap * sizeof(*store->likes));
    if (grown == NULL) {
        return BOARD_ERR_NO_MEMORY;
    }
    store->likes = grown;
    store->like_cap = new_cap;
    store->likes[store->like_count].post_id = post_id;
    store->likes[store->like_count].member_id = member_id;
    store->like_count++;
    post->like_count++;
    return BOARD_OK;
}

static int listed(const struct post *post, const struct category *category, int notice_pass)
{
    int match = post->status == POST_PUBLISHED && post->notice == notice_pass;
    if (match && category != NULL) {
        match = post->category_id == category->id;
    }
    return match;
}

/* 공지가 먼저, 그다음 최신 글 순서. total 에는 조건에 맞는 전체 건수 */
size_t post_list(const struct board_store *store, const struct board_page *page, const char *category_code,
                 const struct post **out, size_t cap, long *total)
{
    const struct category *category = NULL;
    size_t offset = paging_offset(page);
    size_t written = 0;
    size_t matched = 0;
    int pass;
    if (category_code != NULL) {
        category = category_find_code(store, category_code);
        if (category == NULL) {
            *total = 0;
            return 0;
        }
    }
    for (pass = 1; pass >= 0; pass--) {
        size_t i = store->post_count;
        while (i > 0) {
            const struct post *post = &store->posts[--i];
            if (!listed(post, category, pass)) {
                continue;
            }
            if (matched >= offset && written < cap && written < (size_t)page->size) {
                out[written++] = post;
            }
            matched++;
        }
    }
    *total = (long)matched;
    return written;
}

size_t post_list_recent(const struct board_store *store, const struct post **out, size_t cap, long *total)
{
    struct board_page page = paging_parse(NULL, NULL);
    // [BadCode][OOP-17] 만든 구조체(복합 리터럴)를 어디에도 쓰지 않는 문장
    (struct board_page){ 1, BOARD_PAGE_SIZE_DEFAULT };
    return post_list(store, &page, NULL, out, cap, total);
}

void post_headline(const struct board_store *store, const struct post *post, char *out, size_t cap)
{
    const struct category *category = category_find(store, post->category_id);
    const char *code = "-";
    if (category != NULL) {
        code = category->code;
    }
    char line[BOARD_LINE_MAX] = "";
    text_format("[%s] %s (%d)", &line, code, post->title, post->view_count);
    text_copy(out, cap, line);
}
