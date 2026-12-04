#include <string>
#include <vector>

#include "board/board_store.h"
#include "board/member_service.h"
#include "board/notification_service.h"
#include "board/post_service.h"
#include "board/search_service.h"
#include "board/statistics.h"
#include "board/text_utils.h"
#include "test_framework.h"

namespace {

struct Fixture {
    board::BoardStore store;
    board::MemberService members;
    board::PostService posts;
    long admin;
    long user;
    long other;
    long category;

    Fixture() : members(store), posts(store, members), admin(0), user(0), other(0), category(0) {
        admin = members.join("admin", "운영자", "admin-password");
        user = members.join("hong", "홍길동", "hong-password");
        other = members.join("kim", "김철수", "kim-password");
        category = store.add_category("자유게시판", 1);
    }
};

class RecordingSender : public board::NotificationSender {
public:
    bool send(const board::Notification& notification) override {
        messages.push_back(notification.message());
        return true;
    }

    std::vector<std::string> messages;
};

}  // namespace

TEST(member_join_and_login) {
    Fixture f;
    const board::Member& member = f.members.login("hong", "hong-password");
    CHECK_EQ(member.id, f.user);
    CHECK_EQ(member.nickname, std::string("홍길동"));
}

TEST(member_first_join_is_admin) {
    Fixture f;
    CHECK(f.members.is_admin(f.admin));
    CHECK(!f.members.is_admin(f.user));
    CHECK_EQ(std::string(board::role_name(board::ROLE_MODERATOR)), std::string("MODERATOR"));
}

TEST(member_duplicate_login_rejected) {
    Fixture f;
    CHECK_THROWS_CODE(f.members.join("hong", "다른사람", "password-123"), board::ERR_DUPLICATE);
}

TEST(member_wrong_password_rejected) {
    Fixture f;
    CHECK_THROWS_CODE(f.members.login("hong", "wrong-password"), board::ERR_FORBIDDEN);
    CHECK_THROWS_CODE(f.members.join("lee", "이영희", "short"), board::ERR_INVALID_INPUT);
}

TEST(member_change_role_requires_admin) {
    Fixture f;
    CHECK_THROWS_CODE(f.members.change_role(f.user, f.other, board::ROLE_ADMIN), board::ERR_FORBIDDEN);
    f.members.change_role(f.admin, f.other, board::ROLE_ADMIN);
    CHECK(f.members.is_admin(f.other));
}

TEST(member_nickname_and_hash) {
    CHECK_EQ(board::MemberService::normalize_nickname("  홍\t길동 "), std::string("홍 길동"));
    std::string first = board::MemberService::hash_password("hong", "secret-1");
    CHECK_EQ(first.size(), 64u);
    CHECK_EQ(first, board::MemberService::hash_password("hong", "secret-1"));
    CHECK(first != board::MemberService::hash_password("hong", "secret-2"));
}

TEST(post_create_and_list_paging) {
    Fixture f;
    for (int i = 1; i <= 25; ++i) {
        f.posts.create(f.user, f.category, board::logging::format("글 %d", i), "본문");
    }
    std::vector<board::Post> first = f.posts.list(f.category, 1, 10);
    CHECK_EQ(first.size(), 10u);
    CHECK_EQ(first[0].title, std::string("글 25"));
    std::vector<board::Post> third = f.posts.list(f.category, 3, 10);
    CHECK_EQ(third.size(), 5u);
    CHECK_EQ(third[4].title, std::string("글 1"));
    CHECK_EQ(f.store.count_posts(f.category), 25u);
}

TEST(post_page_of_post) {
    Fixture f;
    long target = 0;
    for (int i = 1; i <= 12; ++i) {
        long id = f.posts.create(f.user, f.category, "제목", "본문");
        if (i == 11) {
            target = id;
        }
    }
    board::PageRequest page = f.store.page_of_post(target, 5);
    CHECK_EQ(page.page, 3);
    CHECK_EQ(page.size, 5);
}

TEST(post_create_validates_input) {
    Fixture f;
    CHECK_THROWS_CODE(f.posts.create(f.user, 999, "제목", "본문"), board::ERR_NOT_FOUND);
    CHECK_THROWS_CODE(f.posts.create(f.user, f.category, "   ", "본문"), board::ERR_INVALID_INPUT);
    CHECK_THROWS_CODE(f.posts.create(12345, f.category, "제목", "본문"), board::ERR_FORBIDDEN);
}

TEST(post_update_only_by_owner_or_admin) {
    Fixture f;
    long id = f.posts.create(f.user, f.category, "원래 제목", "본문");
    CHECK_THROWS_CODE(f.posts.update(f.other, id, "남의 글", "x"), board::ERR_FORBIDDEN);
    f.posts.update(f.admin, id, "관리자 수정", "본문");
    CHECK_EQ(f.posts.view(id).title, std::string("관리자 수정"));
}

TEST(post_remove_hides_post_and_comments) {
    Fixture f;
    long id = f.posts.create(f.user, f.category, "삭제할 글", "본문");
    f.posts.add_comment(f.other, id, "댓글");
    f.posts.remove(f.user, id);
    CHECK_EQ(f.store.comments_of(id).size(), 0u);
    CHECK_THROWS_CODE(f.posts.view(id), board::ERR_NOT_FOUND);
}

TEST(post_view_counts) {
    Fixture f;
    long id = f.posts.create(f.user, f.category, "조회수", "본문");
    f.posts.view(id);
    CHECK_EQ(f.posts.view(id).viewCount, 2L);
}

TEST(comment_add_and_list) {
    Fixture f;
    long id = f.posts.create(f.user, f.category, "댓글 테스트", "본문");
    f.posts.add_comment(f.other, id, "  첫 댓글 ");
    f.posts.add_comment(f.user, id, "답글");
    std::vector<board::Comment> list = f.posts.comments(id);
    CHECK_EQ(list.size(), 2u);
    CHECK_EQ(list[0].body, std::string("첫 댓글"));
    CHECK_THROWS_CODE(f.posts.add_comment(f.user, id, "   "), board::ERR_INVALID_INPUT);
}

TEST(search_ranks_title_matches_first) {
    Fixture f;
    long bodyOnly = f.posts.create(f.user, f.category, "점심", "빌드가 끝나면 점심");
    long titleHit = f.posts.create(f.user, f.category, "빌드 질문", "빌드 오류가 납니다");
    board::SearchService search(f.store);
    std::vector<board::SearchHit> hits = search.search("빌드", 10);
    CHECK_EQ(hits.size(), 2u);
    CHECK_EQ(hits[0].postId, titleHit);
    CHECK_EQ(hits[1].postId, bodyOnly);
    CHECK_EQ(hits[0].title, std::string("<mark>빌드</mark> 질문"));
    CHECK_EQ(search.search("없는단어", 10).size(), 0u);
}

TEST(search_snippet_marks_truncation) {
    CHECK_EQ(board::SearchService::snippet("short body", "body", 40), std::string("short body"));
    std::string longer = board::SearchService::snippet("0123456789abcdefghij", "abc", 6);
    CHECK_EQ(longer, std::string("789abc..."));
}

TEST(status_labels) {
    CHECK_EQ(std::string(board::status_label(board::POST_PUBLISHED)), std::string("published"));
    CHECK_EQ(std::string(board::status_label(board::POST_HIDDEN)), std::string("hidden"));
}

TEST(notification_flush_delivers_queue) {
    board::NotificationService service;
    service.enqueue(1, board::NOTIFY_COMMENT, "댓글 알림");
    service.enqueue(2, board::NOTIFY_NOTICE, "공지 알림");
    CHECK_EQ(service.pending_count(), 2u);
    RecordingSender sender;
    CHECK_EQ(service.flush(sender), 2u);
    CHECK_EQ(service.pending_count(), 0u);
    CHECK_EQ(sender.messages[1], std::string("공지 알림"));
    CHECK_EQ(service.retry_count(), 0u);
}

TEST(notification_worker_drains_queue) {
    RecordingSender sender;
    {
        board::NotificationService service;
        service.start_worker(sender);
        service.enqueue(1, board::NOTIFY_MENTION, "언급 1");
        service.enqueue(1, board::NOTIFY_MENTION, "언급 2");
        service.stop_worker();
    }
    CHECK_EQ(sender.messages.size(), 2u);
}

TEST(statistics_snapshot_counts) {
    Fixture f;
    long a = f.posts.create(f.user, f.category, "하나", "본문");
    f.posts.create(f.user, f.category, "둘", "본문");
    f.posts.create(f.other, f.category, "셋", "본문");
    f.posts.add_comment(f.other, a, "댓글");
    board::StatisticsService stats(f.store);
    board::StatisticsSnapshot snapshot = stats.snapshot(2);
    CHECK_EQ(snapshot.members, 3L);
    CHECK_EQ(snapshot.posts, 3L);
    CHECK_EQ(snapshot.comments, 1L);
    CHECK_EQ(snapshot.daily.size(), 1u);
    CHECK_EQ(snapshot.daily[0].posts, 3);
    CHECK_EQ(snapshot.daily[0].comments, 1);
    CHECK_EQ(snapshot.topAuthors.size(), 2u);
    CHECK_EQ(snapshot.topAuthors[0].first, std::string("홍길동"));
    CHECK_EQ(snapshot.topAuthors[0].second, 2L);
}

TEST(statistics_percent_and_average) {
    CHECK_EQ(board::StatisticsService::percent(1, 3), 33);
    CHECK_EQ(board::StatisticsService::percent(5, 0), 0);
    board::StatisticsSnapshot snapshot;
    snapshot.posts = 6;
    board::DailyCount day = {"2026-12-01", 4, 0};
    snapshot.daily.push_back(day);
    snapshot.daily.push_back(day);
    CHECK(board::StatisticsService::average_per_day(snapshot) > 2.9);
}

TEST(legacy_report_truncates_rows) {
    board::StatisticsSnapshot snapshot;
    snapshot.members = 2;
    snapshot.posts = 3;
    board::DailyCount first = {"2026-12-01", 2, 1};
    board::DailyCount second = {"2026-12-02", 1, 0};
    snapshot.daily.push_back(first);
    snapshot.daily.push_back(second);
    snapshot.topAuthors.push_back(std::make_pair(std::string("홍길동"), 2L));
    bool truncated = false;
    std::string report = board::legacy::render_report(snapshot, 1, &truncated);
    CHECK(truncated);
    CHECK(report.find("2026-12-01") != std::string::npos);
    CHECK(report.find("2026-12-02") == std::string::npos);
    CHECK(report.find("홍길동 (2)") != std::string::npos);
}

TEST(legacy_parse_flag_known_values) {
    bool value = false;
    CHECK(board::legacy::parse_flag("on", &value));
    CHECK(value);
    CHECK(board::legacy::parse_flag("off", &value));
    CHECK(!value);
    CHECK(!board::legacy::parse_flag(nullptr, &value));
}
