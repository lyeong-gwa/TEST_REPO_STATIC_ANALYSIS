/* test_text.c - 문자열 유틸리티와 페이지 계산 */
#include <stdlib.h>
#include <string.h>

#include "../include/board/board.h"
#include "../include/board/text.h"
#include "unit.h"

static void test_trim(struct unit_runner *r)
{
    char buf[32] = "";
    text_copy(buf, sizeof(buf), "  \t 안녕 하세요 \n");
    UNIT_EQ_STR(r, "안녕 하세요", text_trim(buf));
    text_copy(buf, sizeof(buf), "   ");
    UNIT_EQ_STR(r, "", text_trim(buf));
}

static void test_lower_keeps_utf8(struct unit_runner *r)
{
    char buf[32] = "";
    text_lower(buf, sizeof(buf), "Board 게시판 OK");
    UNIT_EQ_STR(r, "board 게시판 ok", buf);
}

static void test_find_ci(struct unit_runner *r)
{
    UNIT_TRUE(r, text_contains_ci("Hello World", "WORLD"));
    UNIT_TRUE(r, !text_contains_ci("Hello", "help"));
    UNIT_TRUE(r, !text_contains_ci(NULL, "x"));
    UNIT_EQ_STR(r, "World", text_find_ci("Hello World", "wor"));
}

static void test_strip_tags(struct unit_runner *r)
{
    char buf[64] = "";
    size_t len = text_strip_tags(buf, sizeof(buf), "<p>안녕<b>하세요</b></p>!");
    UNIT_EQ_STR(r, "안녕하세요!", buf);
    UNIT_EQ_LONG(r, strlen("안녕하세요!"), len);
}

static void test_csv_escape(struct unit_runner *r)
{
    char buf[64] = "";
    text_csv_escape(buf, sizeof(buf), "plain");
    UNIT_EQ_STR(r, "plain", buf);
    text_csv_escape(buf, sizeof(buf), "a,b");
    UNIT_EQ_STR(r, "\"a,b\"", buf);
    text_csv_escape(buf, sizeof(buf), "say \"hi\"");
    UNIT_EQ_STR(r, "\"say \"\"hi\"\"\"", buf);
}

static void test_count_links(struct unit_runner *r)
{
    UNIT_EQ_LONG(r, 2, text_count_links("http://a.example https://b.example httpx"));
    UNIT_EQ_LONG(r, 0, text_count_links("링크 없음"));
}

static void test_forbidden_word(struct unit_runner *r)
{
    UNIT_EQ_STR(r, "casino", text_find_forbidden("best CASINO here"));
    UNIT_EQ_STR(r, "도박", text_find_forbidden("온라인 도박 광고"));
    UNIT_TRUE(r, text_find_forbidden("평범한 글") == NULL);
}

static void test_char_count(struct unit_runner *r)
{
    UNIT_EQ_LONG(r, 5, text_char_count("abc가나"));
    UNIT_EQ_LONG(r, 0, text_char_count(""));
}

static void test_summary(struct unit_runner *r)
{
    char buf[64] = "";
    text_summary(buf, sizeof(buf), "가나다라마바사", 3);
    UNIT_EQ_STR(r, "가나다...", buf);
    text_summary(buf, sizeof(buf), "짧은 글", 10);
    UNIT_EQ_STR(r, "짧은 글", buf);
}

static void test_summary_small_buffer(struct unit_runner *r)
{
    char buf[8] = "";
    text_summary(buf, sizeof(buf), "가나다라마바사", 5);
    UNIT_EQ_STR(r, "가...", buf);
}

static void test_copy_truncates(struct unit_runner *r)
{
    char buf[4] = "";
    UNIT_EQ_LONG(r, 3, text_copy(buf, sizeof(buf), "abcdef"));
    UNIT_EQ_STR(r, "abc", buf);
}

static void test_dup(struct unit_runner *r)
{
    char *copy = text_dup("복사본");
    UNIT_TRUE(r, copy != NULL);
    UNIT_EQ_STR(r, "복사본", copy);
    free(copy);
}

static void test_paging_defaults(struct unit_runner *r)
{
    struct board_page page = paging_parse("abc", "-5");
    UNIT_EQ_LONG(r, 1, page.page);
    UNIT_EQ_LONG(r, BOARD_PAGE_SIZE_DEFAULT, page.size);
    page = paging_parse(NULL, "");
    UNIT_EQ_LONG(r, 1, page.page);
}

static void test_paging_clamp(struct unit_runner *r)
{
    struct board_page page = paging_parse("3", "500");
    UNIT_EQ_LONG(r, 3, page.page);
    UNIT_EQ_LONG(r, BOARD_PAGE_SIZE_MAX, page.size);
}

static void test_paging_math(struct unit_runner *r)
{
    struct board_page page = paging_parse("2", "10");
    UNIT_EQ_LONG(r, 10, paging_offset(&page));
    UNIT_EQ_LONG(r, 3, paging_total_pages(21, 10));
    UNIT_EQ_LONG(r, 0, paging_total_pages(0, 10));
}

void text_tests(struct unit_runner *r)
{
    unit_run(r, "text_trim", test_trim);
    unit_run(r, "text_lower_keeps_utf8", test_lower_keeps_utf8);
    unit_run(r, "text_find_ci", test_find_ci);
    unit_run(r, "text_strip_tags", test_strip_tags);
    unit_run(r, "text_csv_escape", test_csv_escape);
    unit_run(r, "text_count_links", test_count_links);
    unit_run(r, "text_forbidden_word", test_forbidden_word);
    unit_run(r, "text_char_count", test_char_count);
    unit_run(r, "text_summary", test_summary);
    unit_run(r, "text_summary_small_buffer", test_summary_small_buffer);
    unit_run(r, "text_copy_truncates", test_copy_truncates);
    unit_run(r, "text_dup", test_dup);
    unit_run(r, "paging_defaults", test_paging_defaults);
    unit_run(r, "paging_clamp", test_paging_clamp);
    unit_run(r, "paging_math", test_paging_math);
}
