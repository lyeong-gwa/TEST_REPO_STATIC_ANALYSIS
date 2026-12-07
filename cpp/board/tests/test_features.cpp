#include <string>
#include <vector>

#include "board/access_flags.h"
#include "board/attachment_cache.h"
#include "board/bookmark.h"
#include "board/domain.h"
#include "board/draft_buffer.h"
#include "board/engagement.h"
#include "board/legacy_text.h"
#include "board/notice_banner.h"
#include "board/page_nav.h"
#include "../include/board/point_types.h"
#include "../include/board/quota_types.h"
#include "../include/board/reaction_types.h"
#include "board/report_export.h"
#include "board/retry_queue.h"
#include "board/tag_index.h"
#include "board/widget.h"
#include "test_framework.h"

namespace {

bool accept_all(int) {
    return true;
}

}  // namespace

TEST(bookmark_badge_keeps_low_eight_bits) {
    board::bookmark::BookmarkStat stat;
    for (int i = 0; i < 300; ++i) {
        board::bookmark::record_visit(stat);
    }
    CHECK_EQ(static_cast<int>(board::bookmark::visit_badge(stat)), 44);
    CHECK_EQ(board::bookmark::badge_score(stat), 440);
    stat.folder = 513;
    unsigned char slot = 0;
    board::bookmark::store_folder_code(&slot, stat);
    CHECK_EQ(static_cast<int>(slot), 1);
}

TEST(bookmark_card_renders_folder_and_memo) {
    board::bookmark::BookmarkCard card = board::bookmark::make_card(7, "공지", "꼭 읽기", "중요");
    CHECK_EQ(board::bookmark::render_card(card), std::string("[중요] 공지 - 꼭 읽기"));
    CHECK(board::bookmark::valid_folder(999));
    CHECK(!board::bookmark::valid_folder(1000));
}

TEST(page_nav_empty_list_has_no_links) {
    CHECK_EQ(board::page_nav::visible_page_count(0), 0);
    CHECK_EQ(board::page_nav::jump_total(0), 0);
    CHECK_EQ(board::page_nav::label_width(0), 0);
    CHECK_EQ(board::page_nav::page_offset(3, 20), 60);
}

TEST(page_nav_rating_and_progress) {
    CHECK_EQ(board::page_nav::rating_total(), 150);
    CHECK_EQ(static_cast<int>(board::page_nav::weighted_total(2)), 6);
    CHECK_EQ(board::page_nav::filled_cells(50), 4);
}

TEST(access_flags_check_bits) {
    CHECK(board::access::can_delete(board::access::ACCESS_DELETE, false));
    CHECK(!board::access::can_delete(0, false));
    CHECK(board::access::can_delete(0, true));
    CHECK(board::access::can_pin(board::access::ACCESS_PIN, false));
    CHECK(!board::access::can_pin(0, false));
    CHECK(board::access::is_hidden(0x02));
    CHECK(!board::access::is_hidden(0));
    board::access::AccessSet set(board::access::ACCESS_READ | board::access::ACCESS_WRITE);
    CHECK_EQ(set.mask(), 3);
    CHECK(set.allows(board::access::ACCESS_WRITE));
    CHECK(!set.allows(board::access::ACCESS_DELETE));
}

TEST(tag_index_counts_and_cards) {
    board::tags::TagIndex index;
    index.add("c++");
    index.add("c++");
    index.add("java");
    CHECK_EQ(index.tag_count(), 2);
    CHECK(index.has_tag("java"));
    CHECK_EQ(index.count_of("c++"), 2);
    board::tags::TagEntry entry = board::tags::make_entry("c++", "언어", 2);
    CHECK_EQ(board::tags::describe_tag(entry), std::string("c++ (2)"));
    CHECK_EQ(board::tags::tag_link(entry), std::string("/tags/c++"));
}

TEST(attachment_cache_skips_empty_input) {
    CHECK_EQ(board::attachment_cache::content_checksum("", 0), 0);
    CHECK_EQ(board::attachment_cache::thumbnail_header_length("a.png", 0), 0);
    CHECK_EQ(board::attachment_cache::count_zero_bytes("", 0), 0);
    CHECK_EQ(board::attachment_cache::reserve_slot(0), -1);
    CHECK_EQ(board::attachment_cache::upload_parts(0), 0);
    CHECK_EQ(board::attachment_cache::quota_left(0, 5), 0L);
}

TEST(attachment_cache_buffers) {
    board::attachment_cache::ThumbnailBuffer buffer(8);
    buffer.set(2, 'x');
    CHECK_EQ(buffer.get(2), 'x');
    CHECK_EQ(buffer.get(3), '\0');
    board::attachment_cache::UploadSession session;
    session.advance(60);
    session.advance(60);
    CHECK_EQ(session.percent(), 100);
    board::attachment_cache::PreviewCache cache(4);
    cache.put(1, 42);
    CHECK_EQ(cache.get(1), 42);
}

TEST(draft_buffer_copies_are_independent) {
    board::drafts::DraftBuffer draft(32);
    draft.write("first");
    board::drafts::DraftBuffer copy(draft);
    draft.write("changed");
    CHECK_EQ(std::string(copy.text()), std::string("first"));
    board::drafts::RevisionLog log(4);
    log.record(11);
    log.record(12);
    board::drafts::RevisionLog logCopy(log);
    CHECK_EQ(logCopy.count(), 2);
    CHECK_EQ(logCopy.at(1), 12);
    board::drafts::AutosaveSlot slot(3);
    slot.set_stamp(0, 77L);
    board::drafts::AutosaveSlot slotCopy(slot);
    CHECK_EQ(slotCopy.stamp(0), 77L);
}

TEST(report_export_accepts_valid_input) {
    board::report_export::validate_range(1, 5);
    board::report_export::require_title("월간 통계");
    board::report_export::check_format("csv");
    board::report_export::check_page_size(20);
    board::report_export::ensure_writable(false);
    board::report_export::require_member(3);
    static_cast<void>(board::report_export::column_label(1));
    static_cast<void>(board::report_export::sheet_title(1, 2026));
    static_cast<void>(board::report_export::file_suffix(1));
}

TEST(report_export_formats_rows) {
    board::report_export::CsvFormat csv;
    board::report_export::JsonFormat json;
    CHECK_EQ(board::report_export::export_row(csv, "a", "b"), std::string("a,b"));
    CHECK_EQ(board::report_export::export_row(json, "a", "b"), std::string("[\"a\",\"b\"]"));
    CHECK_EQ(csv.extension(), std::string(".csv"));
    board::report_export::ExportJob job("daily");
    job.finish();
    CHECK(job.finished());
    CHECK_EQ(job.name(), std::string("daily"));
}

TEST(widget_init_is_not_overridden_in_constructor) {
    board::widget::RecentPostsWidget recent;
    CHECK_EQ(recent.title(), std::string("최근 글"));
    CHECK_EQ(recent.state(), 2);
    board::widget::PopularTagsWidget tagsWidget;
    CHECK_EQ(tagsWidget.render(), std::string("<p class=\"tags\">인기 태그</p>"));
    board::widget::Widget plain;
    CHECK_EQ(plain.render(), std::string("<div>위젯</div>"));
}

TEST(notice_banner_flatten_keeps_base_fields) {
    board::notice_banner::PinnedBannerInfo pinned = board::notice_banner::make_pinned(5, "서버 점검", 7);
    board::notice_banner::BannerInfo info = board::notice_banner::flatten(pinned);
    CHECK_EQ(info.postId, 5L);
    CHECK_EQ(info.text, std::string("서버 점검"));
    CHECK_EQ(board::notice_banner::latest_text(9, "이벤트"), std::string("이벤트"));
    board::notice_banner::BannerList list;
    list.show(pinned);
    CHECK_EQ(list.current().postId, 5L);
}

TEST(notice_banner_lifecycle) {
    board::notice_banner::NoticeBanner plain;
    CHECK_EQ(plain.shown(), 1);
    board::notice_banner::PinnedNoticeBanner pinned;
    CHECK_EQ(pinned.shown(), 1);
    CHECK_EQ(pinned.label(), std::string("고정 공지"));
    board::notice_banner::BannerPublisher publisher;
    publisher.queue();
    publisher.publish_all();
    CHECK_EQ(publisher.pending(), 0);
    board::notice_banner::NoticeLock lock;
    lock.release();
    CHECK(!lock.held());
}

TEST(legacy_text_copies_and_formats) {
    char name[16];
    CHECK_EQ(board::legacy_text::set_member_name(name, sizeof(name), "kim"), 0);
    CHECK_EQ(std::string(name), std::string("kim"));
    char title[16];
    CHECK_EQ(board::legacy_text::set_board_title(title, sizeof(title), "공지"), 0);
    char nick[16];
    CHECK_EQ(board::legacy_text::set_nickname(nick, sizeof(nick), "lee"), 0);
    char line[64];
    board::legacy_text::format_member_line(line, sizeof(line), "kim", 20);
    CHECK_EQ(std::string(line).find("회원명: kim"), 0u);
    board::legacy_text::format_post_line(line, sizeof(line), "hello", 7, 2);
    CHECK_EQ(std::string(line).find("제목: hello (조회 7"), 0u);
    board::legacy_text::format_audit_line(line, sizeof(line), "admin", "delete", "post-3");
    CHECK_EQ(std::string(line).find("admin delete"), 0u);
}

TEST(retry_queue_drains_deliverable_items) {
    int pending = 2;
    CHECK_EQ(board::retry_queue::drain_queue(pending, 5, &accept_all), 0);
    int lines = 1;
    CHECK_EQ(board::retry_queue::flush_audit(lines, 3, &accept_all), 0);
    int ids = 1;
    CHECK_EQ(board::retry_queue::upload_pending(ids, 3, &accept_all), 0);
    CHECK_EQ(board::retry_queue::drain_queue(pending, 2, &accept_all), 2);
}

TEST(engagement_summaries) {
    board::points::PointEntry entry = board::points::PointEntry();
    entry.amount = 5;
    entry.reason[0] = 'p';
    CHECK_EQ(board::engagement::describe_points(entry), std::string("p +5"));
    board::reactions::ReactionCount count = board::reactions::ReactionCount();
    count.likes = 4;
    count.dislikes = 1;
    CHECK_EQ(board::engagement::net_reactions(count), 3);
    board::quota::QuotaInfo info = board::quota::QuotaInfo();
    info.limitBytes = 10;
    info.usedBytes = 4;
    CHECK(board::engagement::within_quota(info));
    CHECK_EQ(board::engagement::point_level(250), 2);
}
