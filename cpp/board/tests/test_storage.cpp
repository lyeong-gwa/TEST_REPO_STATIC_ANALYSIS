#include <cstdio>
#include <string>
#include <vector>

#include "board/attachment_store.h"
#include "board/audit_log.h"
#include "board/board_store.h"
#include "test_framework.h"

namespace {

long make_post(board::BoardStore& store) {
    board::Post post;
    post.authorId = 1;
    post.categoryId = 1;
    post.title = "첨부 글";
    post.status = board::POST_PUBLISHED;
    return store.add_post(post);
}

}  // namespace

TEST(attachment_save_and_load_roundtrip) {
    board::BoardStore store;
    long postId = make_post(store);
    board::AttachmentStore files(store, boardtest::temp_dir("board-att"));
    std::string data("binary\0data", 11);
    board::Attachment saved = files.save(postId, "../보고서.txt", data);
    CHECK_EQ(saved.originalName, std::string("보고서.txt"));
    CHECK_EQ(saved.size, 11L);
    CHECK_EQ(files.load(saved), data);
    CHECK_EQ(store.attachments_of(postId).size(), 1u);
    CHECK(files.remove_file(saved));
    CHECK_THROWS_CODE(files.load(saved), board::ERR_NOT_FOUND);
}

TEST(attachment_rejects_unknown_post) {
    board::BoardStore store;
    board::AttachmentStore files(store, boardtest::temp_dir("board-att"));
    CHECK_THROWS_CODE(files.save(77, "a.txt", "x"), board::ERR_NOT_FOUND);
}

TEST(attachment_safe_name) {
    CHECK_EQ(board::AttachmentStore::safe_name("C:\\temp\\a?b.txt"), std::string("a_b.txt"));
    CHECK_EQ(board::AttachmentStore::safe_name(".."), std::string());
}

TEST(attachment_chunk_offsets) {
    std::vector<long> offsets = board::AttachmentStore::chunk_offsets(10000, 4096);
    CHECK_EQ(offsets.size(), 3u);
    CHECK_EQ(offsets[2], 8192L);
    CHECK_EQ(board::AttachmentStore::chunk_offsets(0, 4096).size(), 0u);
}

TEST(attachment_adler32_known_value) {
    std::string text("Wikipedia");
    CHECK_EQ(board::AttachmentStore::adler32(text.data(), text.size(), 1), 0x11E60398UL);
}

TEST(audit_record_and_read_back) {
    std::string dir = boardtest::temp_dir("board-audit");
    std::string path(dir);
    path.append("/audit.log");
    board::AuditLog audit(path);
    audit.record(1, "post.create", "post:1");
    audit.record(2, "post|delete", "post:1");
    std::vector<board::AuditEvent> events = audit.read_all();
    CHECK_EQ(events.size(), 2u);
    CHECK_EQ(events[0].actorId, 1L);
    CHECK_EQ(events[1].action, std::string("post/delete"));
    CHECK_EQ(events[1].target, std::string("post:1"));
    std::remove(path.c_str());
}

TEST(audit_hourly_histogram) {
    std::string dir = boardtest::temp_dir("board-audit");
    std::string path(dir);
    path.append("/audit.log");
    board::AuditLog audit(path);
    audit.record(1, "member.login", "member:1");
    audit.record(1, "member.logout", "member:1");
    std::vector<int> histogram = audit.hourly_histogram();
    CHECK_EQ(histogram.size(), 24u);
    int total = 0;
    for (std::size_t i = 0; i < histogram.size(); ++i) {
        total += histogram[i];
    }
    CHECK_EQ(total, 2);
    std::remove(path.c_str());
}
