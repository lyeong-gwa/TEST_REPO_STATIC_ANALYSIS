/* test_ops.c - 공지, 즐겨찾기, 포인트, 문의, 신고, 통계, 이관 도구 */
#include <stdlib.h>
#include <string.h>

#include "../include/board/bookmark.h"
#include "../include/board/bookmark_rule.h"
#include "../include/board/dashboard.h"
#include "../include/board/inquiry.h"
#include "../include/board/legacy.h"
#include "../include/board/moderation.h"
#include "../include/board/notice.h"
#include "../include/board/notice_rule.h"
#include "../include/board/point.h"
#include "../include/board/point_rule.h"
#include "unit.h"

static void test_notice(struct unit_runner *r)
{
    struct board_store store = { 0 };
    struct notice_item items[4] = { { 0 } };
    struct notice_item second = { 0 };
    struct member viewer = { 0 };
    struct notice_item *heap = malloc(sizeof(*heap));
    char title[8] = "";
    size_t n;
    size_t i;
    UNIT_TRUE(r, board_store_init(&store, "/tmp") == BOARD_OK);
    UNIT_TRUE(r, board_seed_demo(&store) == BOARD_OK);
    for (i = 0; i < store.post_count; i++) {
        store.posts[i].notice = 0;
    }
    store.posts[0].notice = 1;
    n = notice_collect(&store, items, 4);
    UNIT_EQ_LONG(r, 1, n);
    UNIT_EQ_LONG(r, 1, items[0].pinned);
    items[0].views = 5;
    items[1].views = 7;
    UNIT_EQ_LONG(r, 12, notice_view_sum(items, 2));
    UNIT_EQ_LONG(r, 1, notice_activate(NOTICE_ACTIVE));
    UNIT_EQ_LONG(r, 0, notice_over_limit(2, NOTICE_MAX_PINNED));
    UNIT_EQ_LONG(r, 1, notice_can_edit(1, 1, 0, 0, 0, 0));
    UNIT_EQ_LONG(r, 0, notice_can_edit(1, 0, 0, 0, 0, 0));
    items[0].next = &second;
    UNIT_EQ_LONG(r, 1, notice_has_next(&items[0]));
    UNIT_EQ_LONG(r, 0, notice_set_title(title, sizeof(title), "공지"));
    UNIT_EQ_STR(r, "공지", title);
    UNIT_EQ_LONG(r, -1, notice_set_title(title, sizeof(title), "너무 긴 공지 제목"));
    UNIT_EQ_LONG(r, 80, notice_title_limit());
    UNIT_EQ_LONG(r, 1, notice_can_pin(2));
    viewer.active = 1;
    viewer.role = ROLE_USER;
    UNIT_EQ_LONG(r, 1, notice_visible_count(&viewer, items, 2));
    UNIT_EQ_LONG(r, 7, notice_policy_summary(2));
    UNIT_EQ_LONG(r, 104, notice_legacy_code(4));
    notice_release(heap);
    notice_release(NULL);
    board_store_destroy(&store);
}

static void test_bookmark(struct unit_runner *r)
{
    struct bookmark_list list = { NULL, 0, 0 };
    struct bookmark_counter counter = { 42, 1 };
    char out[32] = "";
    bookmark_list_init(&list);
    UNIT_EQ_LONG(r, BOARD_OK, bookmark_add(&list, 1, 10, BOOKMARK_FLAG_STAR));
    UNIT_EQ_LONG(r, BOARD_OK, bookmark_add(&list, 1, 11, 0));
    UNIT_EQ_LONG(r, 1, bookmark_count_flagged(list.items, list.count));
    UNIT_EQ_LONG(r, 1, bookmark_has_flag(3, BOOKMARK_FLAG_READ_LATER));
    UNIT_EQ_LONG(r, 0, bookmark_has_flag(1, BOOKMARK_FLAG_READ_LATER));
    UNIT_EQ_LONG(r, 1, bookmark_page_ok(1, 3, 10));
    bookmark_label(&list.items[0], out, sizeof(out));
    UNIT_EQ_STR(r, "#10", out);
    UNIT_EQ_LONG(r, 2, bookmark_weight(list.items, list.count));
    UNIT_EQ_LONG(r, 2, bookmark_trim(&list, 5));
    bookmark_apply_counter(&list.items[1], counter);
    UNIT_EQ_LONG(r, 42, list.items[1].rank);
    UNIT_EQ_LONG(r, 1, bookmark_can_remove(0x04, 0));
    bookmark_describe(&list.items[0], out, sizeof(out));
    UNIT_EQ_STR(r, "즐겨찾기 글 10", out);
    UNIT_EQ_LONG(r, 50, bookmark_page_size(2));
    UNIT_EQ_LONG(r, 7, bookmark_encode(3));
    bookmark_list_free(&list);
    UNIT_EQ_LONG(r, 0, list.count);
}

static void test_point(struct unit_runner *r)
{
    struct point_account account = { 1, 1250, 300, 50 };
    long balances[2] = { 4, 6 };
    long amounts[3] = { 1, 2, 3 };
    char out[64] = "";
    point_summary(&account, out, sizeof(out));
    UNIT_EQ_STR(r, "포인트 1250 (적립 300)", out);
    UNIT_EQ_LONG(r, POINT_POST_REWARD * 5, point_bonus(POINT_GRADE_GOLD));
    UNIT_EQ_LONG(r, 0, point_exceeds(5, 10));
    UNIT_EQ_LONG(r, 670, point_recalc(balances, 2));
    UNIT_EQ_LONG(r, 208, balances[0]);
    UNIT_EQ_LONG(r, 223, balances[1]);
    UNIT_EQ_LONG(r, 6, point_sum(amounts, 3));
    UNIT_EQ_LONG(r, 1250, point_expire(&account));
    UNIT_EQ_LONG(r, 1, point_balanced(1.5, 1.5));
    UNIT_EQ_LONG(r, 0, point_balanced(1.0, 2.0));
    UNIT_EQ_LONG(r, 0, point_history_pages(0));
    UNIT_EQ_LONG(r, 10, point_rate_steps());
    point_describe(&account, out, sizeof(out));
    UNIT_EQ_STR(r, "잔액 1250", out);
    UNIT_EQ_LONG(r, 1, point_can_use(100, 50));
    UNIT_EQ_LONG(r, 0, point_can_use(10, 50));
    UNIT_EQ_LONG(r, 366, point_retention(1));
}

static void test_inquiry(struct unit_runner *r)
{
    struct inquiry items[2] = { { 0 } };
    struct comment reply = { 0 };
    char title[8] = "";
    char out[64] = "";
    items[0].id = 7;
    items[0].priority = 3;
    items[0].attempts = 2;
    strcpy(items[0].title, "문의");
    items[1].priority = 1;
    UNIT_EQ_LONG(r, 1, inquiry_count_urgent(items, 2));
    UNIT_EQ_LONG(r, 1, inquiry_has_reply_right(4, 4));
    UNIT_EQ_LONG(r, 0, inquiry_has_reply_right(1, 4));
    UNIT_EQ_LONG(r, 0, inquiry_can_answer(1, 0, 0, 0, 0, 0));
    UNIT_EQ_LONG(r, 1, inquiry_can_answer(1, 1, 0, 0, 0, 0));
    inquiry_summary(&items[0], out, sizeof(out));
    UNIT_EQ_STR(r, "[문의 7] 문의", out);
    UNIT_EQ_LONG(r, 4, inquiry_total_wait(items, 2));
    UNIT_EQ_LONG(r, 3, inquiry_escalate(&items[0]));
    items[0].answer = malloc(4 * sizeof(char));
    inquiry_clear(&items[0]);
    UNIT_TRUE(r, items[0].answer == NULL);
    strcpy(reply.content, "abc");
    UNIT_EQ_LONG(r, 3, inquiry_reply_length(&reply));
    UNIT_EQ_LONG(r, 0, inquiry_set_title(title, sizeof(title), "ok"));
    UNIT_EQ_LONG(r, 0, inquiry_deliver(2, 5));
    UNIT_EQ_LONG(r, 1, inquiry_deliver(2, 1));
}

static void test_moderation(struct unit_runner *r)
{
    struct moderation_ticket other = { 0 };
    struct moderation_ticket ticket = { 9, 3, 5, 2, NULL };
    struct sanction_counter counter = { 12, 0 };
    char out[64] = "";
    moderation_label(&ticket, out, sizeof(out));
    UNIT_EQ_STR(r, "R03-9", out);
    UNIT_EQ_LONG(r, 2, moderation_status_for(2));
    UNIT_EQ_LONG(r, 1, moderation_score_ok(1, 3, 10));
    UNIT_EQ_LONG(r, 15, moderation_penalty(&ticket, 1));
    ticket.next = &other;
    UNIT_EQ_LONG(r, 1, moderation_has_next(&ticket));
    UNIT_EQ_LONG(r, 7, moderation_ban_days(1));
    moderation_apply(&ticket, counter);
    UNIT_EQ_LONG(r, 12, ticket.score);
    UNIT_EQ_LONG(r, 0, moderation_review_pages(0));
    UNIT_EQ_LONG(r, 1, moderation_can_hide(0x08, 0));
    moderation_notice(&ticket, out, sizeof(out));
    UNIT_EQ_STR(r, "신고 접수: 글 9", out);
    UNIT_EQ_LONG(r, 0, moderation_dispatch(2, 5));
}

static void test_dashboard(struct unit_runner *r)
{
    long values[2] = { 4, 6 };
    long totals[3] = { 1, 2, 3 };
    struct dashboard_counter counter = { 120, 3 };
    UNIT_EQ_LONG(r, 1, dashboard_has_view(4, 4));
    UNIT_EQ_LONG(r, 0, dashboard_hot(50, 100));
    UNIT_EQ_LONG(r, 1320, dashboard_normalize(values, 2));
    UNIT_EQ_LONG(r, 1, dashboard_can_export(1, 1, 0, 0, 0, 0));
    UNIT_EQ_LONG(r, 6, dashboard_total(totals, 3));
    UNIT_EQ_LONG(r, 1, dashboard_ratio_equal(0.5, 0.5));
    UNIT_EQ_LONG(r, 60, dashboard_refresh_seconds());
    UNIT_EQ_LONG(r, 12, dashboard_level(counter));
    UNIT_EQ_LONG(r, 0, dashboard_page_links(0));
    UNIT_EQ_LONG(r, 1, dashboard_can_view(0x10, 0));
    UNIT_EQ_LONG(r, 10, dashboard_ratio_steps());
    UNIT_EQ_LONG(r, 365, dashboard_retention(400));
}

static void test_legacy(struct unit_runner *r)
{
    struct legacy_record record = { 0 };
    struct legacy_record next = { 0 };
    struct post post = { 0 };
    long scores[2] = { 4, 6 };
    char name[8] = "";
    char out[32] = "";
    strcpy(record.code, "A-1");
    UNIT_EQ_LONG(r, 5, legacy_label(&record, out, sizeof(out)));
    UNIT_EQ_STR(r, "L-A-1", out);
    UNIT_EQ_LONG(r, 1, legacy_in_range(1, 5, 10));
    UNIT_EQ_LONG(r, 232, legacy_recalc_scores(scores, 2));
    record.next = &next;
    UNIT_EQ_LONG(r, 1, legacy_has_next(&record));
    UNIT_EQ_LONG(r, 1, legacy_amount_matches(100.0, 100.0));
    post.view_count = 10;
    post.like_count = 2;
    UNIT_EQ_LONG(r, 16, legacy_post_weight(&post));
    UNIT_EQ_LONG(r, 10, legacy_fee_steps());
    UNIT_EQ_LONG(r, 0, legacy_set_name(name, sizeof(name), "abc"));
    UNIT_EQ_STR(r, "abc", name);
    UNIT_EQ_LONG(r, 1, legacy_can_archive(400));
    UNIT_EQ_LONG(r, 0, legacy_can_archive(10));
    UNIT_EQ_LONG(r, 0, legacy_sync(2, 5));
}

void ops_tests(struct unit_runner *runner)
{
    unit_run(runner, "notice_list_and_rules", test_notice);
    unit_run(runner, "bookmark_list_and_flags", test_bookmark);
    unit_run(runner, "point_account_and_recalc", test_point);
    unit_run(runner, "inquiry_flow", test_inquiry);
    unit_run(runner, "moderation_flow", test_moderation);
    unit_run(runner, "dashboard_figures", test_dashboard);
    unit_run(runner, "legacy_import_tools", test_legacy);
}
