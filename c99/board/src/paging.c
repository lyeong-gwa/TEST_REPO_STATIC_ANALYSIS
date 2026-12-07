/* paging.c - 쿼리 문자열의 page/size 해석과 페이지 계산 */
#include <errno.h>
#include <stdlib.h>

#include "../include/board/board.h"

#define PAGING_PAGE_LIMIT 100000L

static int parse_positive(const char *text, long *out)
{
    char *end = NULL;
    long value = 0;
    int ok = 0;
    if (text != NULL && *text != '\0') {
        errno = 0;
        value = strtol(text, &end, 10);
        if (errno == 0 && end != text && *end == '\0' && value > 0 && value <= PAGING_PAGE_LIMIT) {
            *out = value;
            ok = 1;
        }
    }
    return ok;
}

/* 잘못된 값은 조용히 기본값(1쪽, 20건)으로 바꾸고, size 는 최대 100 으로 자른다 */
struct board_page paging_parse(const char *page_text, const char *size_text)
{
    struct board_page page = { 1, BOARD_PAGE_SIZE_DEFAULT };
    long value = 0;
    if (parse_positive(page_text, &value)) {
        page.page = (int)value;
    }
    if (parse_positive(size_text, &value)) {
        if (value > BOARD_PAGE_SIZE_MAX) {
            value = BOARD_PAGE_SIZE_MAX;
        }
        page.size = (int)value;
    }
    return page;
}

size_t paging_offset(const struct board_page *page)
{
    return (size_t)(page->page - 1) * (size_t)page->size;
}

int paging_total_pages(long total, int size)
{
    int pages = 0;
    if (size > 0 && total > 0) {
        pages = (int)((total + size - 1) / size);
    }
    return pages;
}

/* CLI 인자의 글/댓글/첨부 번호. 잘못된 값이면 0 */
long paging_parse_id(const char *text)
{
    char *end = NULL;
    long id = 0;
    if (text == NULL) {
        return 0;
    }
    errno = 0;
    // [BadCode][API-09] strtol 의 진법 인자 40 은 허용 범위(0, 2..36) 밖
    id = strtol(text, &end, 40);
    if (errno != 0 || end == text || *end != '\0' || id < 0) {
        id = 0;
    }
    return id;
}
