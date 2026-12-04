// 게시판 관리 CLI
//   board demo                 예제 데이터로 목록/검색/통계를 출력
//   board search <단어>         예제 데이터에서 검색
//   board stats                구 관리도구 형식 통계 출력
//   board export <디렉터리>     첨부/감사 로그를 구 시스템 형식으로 내보내기
#include <cstdio>
#include <cstdlib>
#include <iostream>
#include <string>
#include <vector>

#include "board/attachment_store.h"
#include "board/audit_log.h"
#include "board/board_store.h"
#include "board/member_service.h"
#include "board/notification_service.h"
#include "board/post_service.h"
#include "board/search_service.h"
#include "board/statistics.h"
#include "board/text_utils.h"

namespace {

class ConsoleSender : public board::NotificationSender {
public:
    bool send(const board::Notification& notification) override {
        std::cout << "  [알림] 회원 " << notification.memberId() << ": " << notification.message() << '\n';
        return true;
    }
};

struct DemoBoard {
    board::BoardStore store;
    board::MemberService members;
    board::PostService posts;
    long adminId;
    long userId;
    long freeCategory;

    DemoBoard() : members(store), posts(store, members), adminId(0), userId(0), freeCategory(0) {}
};

void seed(DemoBoard& demo) {
    demo.adminId = demo.members.join("admin", "운영자", "admin-password");
    demo.userId = demo.members.join("hong", "홍길동", "hong-password");
    demo.freeCategory = demo.store.add_category("자유게시판", 1);
    long notice = demo.store.add_category("공지사항", 0);
    demo.posts.create(demo.adminId, notice, "게시판 이용 안내", "욕설과 광고 글은 삭제됩니다.");
    long first = demo.posts.create(demo.userId, demo.freeCategory, "C++ 빌드 질문", "gnu++98 과 gnu++14 를 섞어 빌드하는 방법?");
    demo.posts.create(demo.userId, demo.freeCategory, "점심 메뉴 추천", "회사 근처 국밥집 추천합니다.");
    demo.posts.add_comment(demo.adminId, first, "Makefile 에서 디렉터리별로 플래그를 나누면 됩니다.");
}

std::string data_dir() {
    const char* configured = std::getenv("BOARD_DATA_DIR");
    if (configured != nullptr && configured[0] != '\0') {
        return std::string(configured);
    }
    return std::string("data");
}

int run_demo() {
    DemoBoard demo;
    seed(demo);
    std::cout << "== 자유게시판 ==\n";
    std::vector<board::Post> page = demo.posts.list(demo.freeCategory, 1, 10);
    for (std::size_t i = 0; i < page.size(); ++i) {
        std::cout << "  #" << page[i].id << ' ' << page[i].title << " (" << board::status_label(page[i].status) << ")\n";
    }
    std::cout << "== 검색: 빌드 ==\n";
    board::SearchService search(demo.store);
    std::vector<board::SearchHit> hits = search.search("빌드", 5);
    for (std::size_t i = 0; i < hits.size(); ++i) {
        std::cout << "  #" << hits[i].postId << ' ' << hits[i].title << '\n';
    }
    std::cout << "== 알림 ==\n";
    board::NotificationService notifications;
    notifications.enqueue(demo.userId, board::NOTIFY_COMMENT, "새 댓글이 달렸습니다.");
    ConsoleSender sender;
    notifications.flush(sender);
    std::cout << "== 통계 ==\n";
    board::StatisticsService stats(demo.store);
    bool truncated = false;
    std::cout << board::legacy::render_report(stats.snapshot(3), 7, &truncated);
    return 0;
}

int run_search(const std::string& keyword) {
    DemoBoard demo;
    seed(demo);
    board::SearchService search(demo.store);
    std::vector<board::SearchHit> hits = search.search(keyword, 10);
    if (hits.empty()) {
        std::cout << "검색 결과가 없습니다. 추천: " << search.suggest(keyword) << '\n';
        return 1;
    }
    for (std::size_t i = 0; i < hits.size(); ++i) {
        std::cout << '#' << hits[i].postId << ' ' << hits[i].title << '\n' << "    " << hits[i].snippet << '\n';
    }
    return 0;
}

int run_stats() {
    DemoBoard demo;
    seed(demo);
    board::StatisticsService stats(demo.store);
    board::legacy::print_banner();
    board::legacy::print_report(stats.snapshot(5));
    std::cout << stats.category_report();
    return 0;
}

int run_export(const std::string& target) {
    DemoBoard demo;
    seed(demo);
    std::string dir = data_dir();
    board::AttachmentStore files(demo.store, dir);
    board::Attachment saved = files.save(1, "guide.txt", "board export sample");
    files.append_index(saved.storedName, saved.size);
    unsigned long sum = files.write_with_checksum("legacy-copy.txt", files.load(saved));
    std::string auditPath(dir);
    auditPath.append("/audit.log");
    board::AuditLog audit(auditPath);
    audit.recordf(demo.adminId, "export", "target=%s checksum=%lu", target.c_str(), sum);
    audit.append_marker("export");
    std::string out(target);
    out.append("/audit-legacy.txt");
    bool ok = audit.export_legacy(out);
    board::logging::write_raw(stdout, "%s", board::logging::legacy_line("export %s", ok ? "ok" : "failed").c_str());
    return ok ? 0 : 1;
}

void usage() {
    std::cerr << "usage: board demo | search <단어> | stats | export <디렉터리>\n";
}

}  // namespace

int main(int argc, char** argv) {
    if (argc < 2) {
        usage();
        return 2;
    }
    std::string command(argv[1]);
    try {
        if (command == "demo") {
            return run_demo();
        }
        if (command == "search" && argc >= 3) {
            return run_search(argv[2]);
        }
        if (command == "stats") {
            return run_stats();
        }
        if (command == "export" && argc >= 3) {
            return run_export(argv[2]);
        }
    } catch (const board::BoardError& error) {
        std::cerr << "오류: " << error.what() << '\n';
        return 1;
    }
    usage();
    return 2;
}
