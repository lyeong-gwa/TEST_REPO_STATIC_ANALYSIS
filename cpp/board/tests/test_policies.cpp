#include <cstdlib>
#include <string>
#include <vector>

#include "board/import_export.h"
#include "../include/board/legacy_import.h"
#include "board/legacy_codes.h"
#include "board/moderation.h"
#include "board/pagination.h"
#include "board/permission.h"
#include "board/rating.h"
#include "test_framework.h"

using namespace board;

TEST(permission_flags_by_role) {
    int user = permission::flags_for_role(ROLE_USER);
    CHECK(permission::has_any(user, permission::PERM_WRITE));
    CHECK(!permission::has_any(user, permission::PERM_ADMIN));
    CHECK(permission::can_open_board(user, permission::PERM_READ));
    CHECK(permission::is_type_enabled(5, 2));
    CHECK(!permission::is_type_enabled(5, 1));
    CHECK_EQ(std::string(permission::write_policy(user)), std::string("open"));
}

TEST(permission_edit_rules) {
    Member owner;
    owner.id = 1;
    Member stranger;
    stranger.id = 2;
    Post post;
    post.authorId = 1;
    int user = permission::flags_for_role(ROLE_USER);
    CHECK(permission::can_edit_post(owner, post, user, false, false, 0));
    CHECK(!permission::can_edit_post(stranger, post, user, false, false, 0));
    CHECK(!permission::outranks(ROLE_USER, ROLE_USER));
    CHECK(permission::is_grade_between(1, 2, 5));
}

TEST(permission_describe_and_label) {
    permission::AccessRule rule = {ROLE_ADMIN, POST_PUBLISHED, permission::SCOPE_MEMBERS, permission::CHANNEL_WEB};
    CHECK_EQ(permission::describe_access(rule), std::string("관리자 / 게시중 / 회원 공개 / 웹"));
    char label[32];
    permission::role_label(label, ROLE_MODERATOR);
    CHECK_EQ(std::string(label), std::string("운영자"));
}

TEST(paging_windows_and_flags) {
    CHECK_EQ(paging::total_pages(45, 20), 3);
    paging::PageWindow window = paging::make_window(5, 10, 2);
    CHECK_EQ(window.first, 3);
    CHECK_EQ(window.last, 7);
    CHECK(paging::is_valid_page(1, 3, 5));
    CHECK(!paging::is_later_page(2, 2));
    CHECK(paging::is_same_ratio(0.5, 0.5));
    paging::PageLink tail = {2, nullptr};
    paging::PageLink head = {1, &tail};
    CHECK(!paging::is_last_page(&head));
    paging::PageCursor cursor(2, 30);
    CHECK_EQ(cursor.page(), 2);
    CHECK_EQ(cursor.size(), 30);
}

TEST(paging_counts_and_sums) {
    int replies[3] = {0, 2, 3};
    CHECK_EQ(paging::count_visible_replies(replies, 3), 2);
    long views[3] = {10, 20, 30};
    CHECK_EQ(paging::sum_view_counts(views, 3), 60L);
    int orders[2] = {50, 99};
    CHECK_EQ(paging::earned_points(orders, 2), 0);
}

TEST(paging_parse_and_labels) {
    CHECK_EQ(paging::parse_page_number("12"), 12);
    CHECK_EQ(paging::page_or_first("abc"), 1);
    CHECK_EQ(paging::page_or_none("7"), 7);
    std::vector<std::string> labels;
    labels.push_back("가");
    CHECK_EQ(paging::list_page_links(labels), std::string("가 "));
    CHECK_EQ(paging::page_owner_label(ROLE_ADMIN), std::string("관리자"));
    CHECK_EQ(std::string(paging::page_mode(permission::flags_for_role(ROLE_USER))), std::string("normal"));
    char* buffer = paging::make_page_buffer(8);
    CHECK(buffer != nullptr);
    paging::release_page_buffer(buffer);
    paging::release_page_buffer(nullptr);
}

TEST(moderation_report_state) {
    std::vector<moderation::Report> reports;
    reports.push_back(moderation::Report(1, 10));
    reports.push_back(moderation::Report(2, 10));
    reports[1].state = moderation::REPORT_RESOLVED;
    CHECK_EQ(moderation::count_open_reports(reports), 1);
    CHECK(!moderation::is_newer_report(2, 2));
    reports[0].state = moderation::REPORT_REVIEWING;
    CHECK(moderation::is_waiting(reports[0]));
    reports[0].state = moderation::REPORT_OPEN;
    CHECK_EQ(moderation::first_open_summary(std::vector<moderation::Report>(1, reports[0])),
             std::string("기타 / 접수 / 낮음 / 없음\n"));
    CHECK_EQ(moderation::describe_report(reports[0]), std::string("기타 / 접수 / 낮음 / 없음"));
    CHECK_EQ(std::string(moderation::sanction_name(reports[0])), std::string("warning"));
}

TEST(moderation_policies) {
    moderation::Report report(3, 11);
    report.severity = moderation::SEVERITY_HIGH;
    CHECK(moderation::needs_escalation(report, true, false, 0, false));
    CHECK(moderation::is_urgent(report));
    CHECK_EQ(moderation::suspension_days(moderation::SEVERITY_HIGH), 30);
    CHECK_EQ(moderation::suspension_days(moderation::SEVERITY_LOW), 3);
    moderation::ReportNode tail = {2, nullptr};
    moderation::ReportNode head = {1, &tail};
    CHECK(!moderation::is_last_node(&head));
    CHECK(moderation::is_within_window(1, 3, 5));
    int counts[3] = {1, 2, 3};
    CHECK_EQ(moderation::total_reports(counts, 3), 6);
    CHECK_EQ(moderation::report_score(counts, 0), 0);
    CHECK_EQ(moderation::reporter_label(ROLE_USER), std::string("회원"));
}

TEST(moderation_reason_parsing) {
    CHECK_EQ(static_cast<int>(moderation::parse_reason(" Spam ")), static_cast<int>(moderation::REASON_SPAM));
    CHECK_EQ(static_cast<int>(moderation::reason_or_other("zzz")), static_cast<int>(moderation::REASON_OTHER));
    CHECK_EQ(static_cast<int>(moderation::reason_or_spam("abuse")), static_cast<int>(moderation::REASON_ABUSE));
    char* evidence = moderation::copy_evidence("증빙");
    CHECK(evidence != nullptr);
    CHECK_EQ(std::string(evidence), std::string("증빙"));
    moderation::release_evidence(evidence);
}

TEST(rating_averages) {
    std::vector<rating::Review> reviews;
    reviews.push_back(rating::Review(1, 5));
    reviews.push_back(rating::Review(2, 3));
    CHECK(rating::has_same_average(rating::average_stars(reviews), 4.0));
    CHECK_EQ(rating::count_rated(reviews), 2);
    CHECK(rating::is_tie(4.0, 4.0));
    CHECK(!rating::is_better(4, 4));
    CHECK(rating::is_valid_stars(1, 3, 5));
    CHECK(rating::average_stars(std::vector<rating::Review>()) < 0.5);
}

TEST(rating_review_details) {
    rating::Review review(1, 4);
    review.text = "좋아요";
    CHECK(!rating::is_featured(review, 0, false, false));
    CHECK_EQ(rating::describe_review(review), std::string("보통 / 웹 / 공개 / 없음"));
    review.badge = rating::BADGE_BEST;
    CHECK_EQ(std::string(rating::badge_name(review)), std::string("best"));
    rating::ReviewNode tail = {2, nullptr};
    rating::ReviewNode head = {1, &tail};
    CHECK(!rating::is_last_review(&head));
    review.badge = rating::BADGE_NONE;
    CHECK_EQ(rating::first_visible_text(std::vector<rating::Review>(1, review)), std::string("좋아요\n"));
    CHECK_EQ(rating::reviewer_label(ROLE_MODERATOR), std::string("운영자"));
    char* copy = rating::copy_review_text(review);
    CHECK(copy != nullptr);
    rating::release_review_text(copy);
}

TEST(rating_parsing_and_sums) {
    CHECK_EQ(rating::parse_stars("4"), 4);
    CHECK_EQ(rating::stars_or_default("x"), 3);
    CHECK_EQ(rating::stars_or_zero("5"), 5);
    int votes[2] = {1, 2};
    CHECK_EQ(rating::sum_helpful(votes, 2), 3);
    int stars[2] = {1, 2};
    CHECK_EQ(rating::bonus_points(stars, 2), 0);
}

TEST(transfer_csv_round_trip) {
    std::vector<transfer::CsvRow> rows = transfer::parse_csv("공지,admin,3\n질문,hong,4\n");
    CHECK_EQ(rows.size(), 2u);
    CHECK_EQ(transfer::export_csv(rows), std::string("공지,admin,3\n질문,hong,4\n"));
    transfer::ImportStats stats = transfer::summarize(rows);
    CHECK_EQ(stats.rows, 2);
    CHECK_EQ(stats.skipped, 0);
    CHECK(transfer::validate_rows(rows));
    CHECK_EQ(std::string(transfer::column_name(1)), std::string("작성자"));
    CHECK_EQ(transfer::checked_column(1), 1);
    CHECK_THROWS_CODE(transfer::checked_column(7), ERR_INVALID_INPUT);
}

TEST(transfer_helpers) {
    long* ids = transfer::grow_ids(nullptr, 4);
    CHECK(ids != nullptr);
    ids[3] = 9;
    std::free(ids);
    std::vector<long> known(1, 7L);
    CHECK(transfer::contains_row_id(known, 7));
    CHECK(!transfer::contains_row_id(known, 8));
    CHECK_EQ(transfer::digit_suffix(7), std::string("789"));
    CHECK_EQ(transfer::normalize_name("a\tb"), std::string("a b"));
    CHECK_EQ(transfer::pending_count(3), 3u);
    CHECK_EQ(transfer::weighted_total(4), 12);
    std::string out;
    transfer::note_stats(out, "%d rows", 3);
    CHECK_EQ(out, std::string("3 rows"));
    transfer::trace_import("posts");
    std::vector<transfer::CsvRow> rows(1);
    rows[0].title = "a";
    CHECK_EQ(transfer::joined_titles(rows), std::string("a;"));
}

TEST(legacy_codes_summary) {
    CHECK_EQ(board_legacy_summary(1, 2, 3), 125);
}

TEST(transfer_legacy_admin_helpers) {
    CHECK_EQ(transfer::parse_hex_id(""), 0L);
    char buffer[2] = {'x', '\0'};
    transfer::clear_row_buffer(buffer, 1);
    CHECK_EQ(static_cast<int>(buffer[0]), 0);
    CHECK_EQ(transfer::read_back(""), std::string());
    CHECK(!transfer::stamp_file("/board-missing-dir/none.csv", "board"));
    CHECK(!transfer::append_note("/board-missing-dir/none.log", "note"));
    CHECK_EQ(transfer::legacy_note("ready"), std::string("ready"));
    CHECK_EQ(transfer::doubled_note("ready"), std::string("ready"));
    CHECK_EQ(transfer::numbered_line(3, "").substr(0, 2), std::string("3:"));
}

TEST(already_applied_state_changes_stay) {
    moderation::ReportLine row = {1L, moderation::REPORT_RESOLVED};
    moderation::resolve_row(row);
    CHECK_EQ(row.state, static_cast<int>(moderation::REPORT_RESOLVED));
    rating::Review review(1L);
    review.state = rating::REVIEW_HIDDEN;
    rating::hide_review(review);
    CHECK(review.state == rating::REVIEW_HIDDEN);
    paging::PageWindow window = {1, 5, 5};
    paging::jump_to_first(window);
    CHECK_EQ(window.first, 1);
    CHECK_EQ(window.last, 5);
    bool include = false;
    legacy::reset_include_flag(&include);
    CHECK(!include);
}
