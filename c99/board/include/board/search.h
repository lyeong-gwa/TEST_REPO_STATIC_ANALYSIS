/* search.h - 글 검색(제목 가중치)과 인기 검색어 */
#ifndef BOARD_SEARCH_H
#define BOARD_SEARCH_H

#include <stddef.h>

#include "board/board.h"

#define SEARCH_SNIPPET_MAX 120
#define SEARCH_KEYWORD_MAX 50
#define SEARCH_POPULAR_MAX 32

struct search_options {
    int limit;
    int title_only;
    int include_hidden;
};

struct search_hit {
    const struct post *post;
    int score;
    char snippet[SEARCH_SNIPPET_MAX];
};

struct keyword_count {
    char keyword[SEARCH_KEYWORD_MAX + 1];
    long count;
};

struct keyword_stats {
    struct keyword_count items[SEARCH_POPULAR_MAX];
    size_t count;
};

struct search_options search_default_options(void);
size_t search_posts(const struct board_store *store, const char *keyword, const struct search_options *options,
                    struct search_hit *hits, size_t cap);
void search_record_keyword(struct keyword_stats *stats, const char *keyword);
size_t search_popular(const struct keyword_stats *stats, const struct keyword_count **out, size_t cap);

#endif
