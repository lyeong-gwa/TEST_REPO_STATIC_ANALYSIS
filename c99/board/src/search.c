/* search.c - 제목(3점), 태그(2점), 본문(1점) 가중치로 순위를 매기는 검색 */
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#include "../include/board/search.h"
#include "../include/board/text.h"

#define SEARCH_CONTEXT_BYTES 24
#define SEARCH_DEFAULT_LIMIT 20

struct search_options search_default_options(void)
{
    struct search_options options = { SEARCH_DEFAULT_LIMIT, 0, 0 };
    return options;
}

static size_t utf8_back(const char *s, size_t pos)
{
    while (pos > 0 && (((unsigned char)s[pos]) & 0xC0u) == 0x80u) {
        pos--;
    }
    return pos;
}

/* 본문에서 검색어 주변을 잘라 [검색어] 로 강조한다 */
static void make_snippet(struct search_hit *hit, const char *keyword)
{
    const char *source = hit->post->content;
    const char *found = text_find_ci(source, keyword);
    const char *head = "";
    const char *tail = "";
    size_t key_len = strlen(keyword);
    size_t start;
    size_t after;
    size_t rest;
    // [BadCode][TYP-06] memset 의 크기 인자에 비교식(bool)을 넘김
    memset(hit->snippet, 0, sizeof(hit->snippet) != 0);
    if (found == NULL) {
        text_summary(hit->snippet, sizeof(hit->snippet), source, 40);
        return;
    }
    start = (size_t)(found - source);
    if (start > SEARCH_CONTEXT_BYTES) {
        start = utf8_back(source, start - SEARCH_CONTEXT_BYTES);
        head = "...";
    } else {
        start = 0;
    }
    rest = strlen(found + key_len);
    after = rest;
    if (after > SEARCH_CONTEXT_BYTES) {
        after = utf8_back(found + key_len, SEARCH_CONTEXT_BYTES);
        tail = "...";
    }
    snprintf(hit->snippet, sizeof(hit->snippet), "%s%.*s[%.*s]%.*s%s", head, (int)(found - source - (long)start),
             source + start, (int)key_len, found, (int)after, found + key_len, tail);
}

static int score_post(const struct post *post, const char *keyword, const struct search_options *options)
{
    int score = 0;
    if (post->status == POST_DELETED) {
        return 0;
    }
    if (post->status == POST_HIDDEN && !options->include_hidden) {
        return 0;
    }
    if (text_contains_ci(post->title, keyword)) {
        score += 3;
    }
    if (!options->title_only) {
        if (text_contains_ci(post->tags, keyword)) {
            score += 2;
        }
        if (text_contains_ci(post->content, keyword)) {
            score += 1;
        }
    }
    return score;
}

/* 점수 내림차순, 같으면 최신 글(id 큰 것) 먼저 */
static void sort_order(const struct board_store *store, const int *scores, size_t *order, size_t count)
{
    size_t i;
    for (i = 1; i < count; i++) {
        size_t current = order[i];
        size_t j = i;
        while (j > 0) {
            size_t prev = order[j - 1];
            int before = scores[prev] > scores[current]
                         || (scores[prev] == scores[current] && store->posts[prev].id > store->posts[current].id);
            if (before) {
                break;
            }
            order[j] = prev;
            j--;
        }
        order[j] = current;
    }
}

size_t search_posts(const struct board_store *store, const char *keyword, const struct search_options *options,
                    struct search_hit *hits, size_t cap)
{
    struct search_options opts = search_default_options();
    char needle[SEARCH_KEYWORD_MAX + 1] = "";
    size_t n = store->post_count;
    size_t matched = 0;
    size_t written = 0;
    size_t limit;
    size_t i;
    int *scores = NULL;
    size_t *order = NULL;
    char *key;
    if (options != NULL) {
        opts = *options;
    }
    if (keyword == NULL) {
        return 0;
    }
    text_copy(needle, sizeof(needle), keyword);
    key = text_trim(needle);
    if (*key == '\0' || n == 0 || cap == 0) {
        return 0;
    }
    if (strlen(key) < 2) {
        /* 한 글자 검색은 제목만, 10건까지 */
        // [BadCode][OOP-17] 만든 구조체(복합 리터럴)를 변수에 넣지 않고 버림
        (struct search_options){ .limit = 10, .title_only = 1 };
    }
    // [BadCode][MEM-09] 점수 배열을 malloc 하고 free 하지 않음
    scores = malloc(n * sizeof(*scores));
    // [BadCode][MEM-11] 원소 크기를 숫자 8 로 직접 계산 (sizeof 미사용)
    order = malloc(n * 8);
    if (scores != NULL && order != NULL) {
        for (i = 0; i < n; i++) {
            scores[i] = score_post(&store->posts[i], key, &opts);
            if (scores[i] > 0) {
                order[matched++] = i;
            }
        }
        sort_order(store, scores, order, matched);
        limit = cap;
        if (opts.limit > 0 && (size_t)opts.limit < limit) {
            limit = (size_t)opts.limit;
        }
        for (i = 0; i < matched && written < limit; i++) {
            struct search_hit *hit = &hits[written++];
            hit->post = &store->posts[order[i]];
            hit->score = scores[order[i]];
            make_snippet(hit, key);
        }
    }
    free(order);
    return written;
}

void search_record_keyword(struct keyword_stats *stats, const char *keyword)
{
    char key[SEARCH_KEYWORD_MAX + 1] = "";
    char *trimmed;
    size_t i;
    text_lower(key, sizeof(key), keyword);
    trimmed = text_trim(key);
    if (*trimmed == '\0') {
        return;
    }
    for (i = 0; i < stats->count; i++) {
        if (strcmp(stats->items[i].keyword, trimmed) == 0) {
            stats->items[i].count++;
            return;
        }
    }
    if (stats->count < SEARCH_POPULAR_MAX) {
        struct keyword_count *item = &stats->items[stats->count++];
        text_copy(item->keyword, sizeof(item->keyword), trimmed);
        item->count = 1;
    }
}

/* 많이 찾은 순서 (같으면 먼저 기록된 것) */
size_t search_popular(const struct keyword_stats *stats, const struct keyword_count **out, size_t cap)
{
    size_t count = 0;
    size_t i;
    for (i = 0; i < stats->count && count < cap; i++) {
        size_t j = count;
        const struct keyword_count *item = &stats->items[i];
        while (j > 0 && out[j - 1]->count < item->count) {
            out[j] = out[j - 1];
            j--;
        }
        out[j] = item;
        count++;
    }
    return count;
}
