/* test_files.c - 첨부 파일 저장/미리보기와 통계, 회원 CSV */
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>

#include "../include/board/attachment.h"
#include "../include/board/board.h"
#include "../include/board/member.h"
#include "../include/board/report.h"
#include "../include/board/text.h"
#include "unit.h"

#define TEST_DIR_MAX 64
#define TEST_DAY 86400L

static int make_dir(char *dir, size_t cap)
{
    text_copy(dir, cap, "/tmp/board-test-XXXXXX");
    return mkdtemp(dir) != NULL;
}

static void remove_dir(struct board_store *store, const char *dir)
{
    char path[BOARD_PATH_MAX + BOARD_FILE_NAME_MAX + 2] = "";
    size_t i;
    for (i = 0; i < store->attachment_count; i++) {
        if (attachment_build_path(store, &store->attachments[i], path, sizeof(path)) == BOARD_OK) {
            remove(path);
        }
    }
    rmdir(dir);
}

static int setup(struct board_store *store, const char *dir)
{
    return board_store_init(store, dir) == BOARD_OK && board_seed_demo(store) == BOARD_OK;
}

static void test_attachment_store_and_preview(struct unit_runner *r)
{
    char dir[TEST_DIR_MAX] = "";
    struct board_store store = { 0 };
    struct attachment_blob *blob = NULL;
    const unsigned char data[11] = { 'h', 'e', 'l', 'l', 'o', ' ', 'b', 'o', 'a', 'r', 'd' };
    const struct attachment *saved;
    long id = 0;
    UNIT_TRUE(r, make_dir(dir, sizeof(dir)));
    UNIT_TRUE(r, setup(&store, dir));
    UNIT_EQ_LONG(r, BOARD_OK, attachment_store(&store, store.posts[2].id, "Guide.TXT", data, sizeof(data), &id));
    saved = attachment_find(&store, id);
    UNIT_TRUE(r, saved != NULL);
    UNIT_EQ_STR(r, "text/plain", saved->content_type);
    UNIT_EQ_LONG(r, 11, saved->size_bytes);
    UNIT_EQ_LONG(r, BOARD_OK, attachment_preview(&store, id, 5, &blob));
    UNIT_EQ_LONG(r, 5, blob->length);
    UNIT_TRUE(r, memcmp(blob->data, "hello", 5) == 0);
    attachment_blob_free(blob);
    UNIT_EQ_LONG(r, BOARD_ERR_NOT_FOUND, attachment_preview(&store, 9999, 5, &blob));
    remove_dir(&store, dir);
    board_store_destroy(&store);
}

static void test_attachment_rejects_extension(struct unit_runner *r)
{
    char dir[TEST_DIR_MAX] = "";
    struct board_store store = { 0 };
    const unsigned char data[2] = { 'M', 'Z' };
    UNIT_TRUE(r, make_dir(dir, sizeof(dir)));
    UNIT_TRUE(r, setup(&store, dir));
    UNIT_EQ_LONG(r, BOARD_ERR_INVALID, attachment_store(&store, store.posts[0].id, "setup.exe", data, sizeof(data), NULL));
    UNIT_EQ_LONG(r, BOARD_ERR_INVALID, attachment_store(&store, store.posts[0].id, "noext", data, sizeof(data), NULL));
    UNIT_TRUE(r, attachment_content_type("photo.JPeG") != NULL);
    UNIT_EQ_LONG(r, 0, store.attachment_count);
    remove_dir(&store, dir);
    board_store_destroy(&store);
}

static void test_attachment_rejects_path(struct unit_runner *r)
{
    char dir[TEST_DIR_MAX] = "";
    struct board_store store = { 0 };
    const unsigned char data[1] = { 'x' };
    UNIT_TRUE(r, make_dir(dir, sizeof(dir)));
    UNIT_TRUE(r, setup(&store, dir));
    UNIT_EQ_LONG(r, BOARD_ERR_INVALID, attachment_store(&store, store.posts[0].id, "../etc.txt", data, 1, NULL));
    UNIT_EQ_LONG(r, BOARD_ERR_INVALID, attachment_store(&store, store.posts[0].id, "a/b.txt", data, 1, NULL));
    UNIT_EQ_LONG(r, BOARD_ERR_NOT_FOUND, attachment_store(&store, 9999, "ok.txt", data, 1, NULL));
    remove_dir(&store, dir);
    board_store_destroy(&store);
}

static void test_attachment_rejects_large(struct unit_runner *r)
{
    char dir[TEST_DIR_MAX] = "";
    struct board_store store = { 0 };
    size_t size = (size_t)ATTACHMENT_MAX_BYTES + 1;
    unsigned char *data = calloc(size, sizeof(*data));
    UNIT_TRUE(r, data != NULL);
    UNIT_TRUE(r, make_dir(dir, sizeof(dir)));
    UNIT_TRUE(r, setup(&store, dir));
    UNIT_EQ_LONG(r, BOARD_ERR_INVALID, attachment_store(&store, store.posts[0].id, "big.zip", data, size, NULL));
    UNIT_EQ_LONG(r, BOARD_OK, attachment_store(&store, store.posts[0].id, "max.zip", data, size - 1, NULL));
    free(data);
    remove_dir(&store, dir);
    board_store_destroy(&store);
}

static void test_report_collect(struct unit_runner *r)
{
    struct board_store store = { 0 };
    board_stats_t stats = { 0 };
    UNIT_TRUE(r, setup(&store, "/tmp"));
    store.members[2].active = 0;
    store.posts[3].status = POST_HIDDEN;
    store.posts[1].view_count = 7;
    UNIT_EQ_LONG(r, BOARD_OK, report_collect(&store, &stats));
    UNIT_EQ_LONG(r, 3, stats.members);
    UNIT_EQ_LONG(r, 2, stats.active_members);
    UNIT_EQ_LONG(r, 4, stats.posts);
    UNIT_EQ_LONG(r, 1, stats.hidden_posts);
    UNIT_EQ_LONG(r, 3, stats.comments);
    UNIT_EQ_LONG(r, 7, stats.views);
    board_store_destroy(&store);
}

static void test_report_members_csv(struct unit_runner *r)
{
    struct board_store store = { 0 };
    char buf[1024] = "";
    size_t got;
    FILE *fp = tmpfile();
    UNIT_TRUE(r, fp != NULL);
    UNIT_TRUE(r, setup(&store, "/tmp"));
    text_copy(store.members[1].nickname, sizeof(store.members[1].nickname), "홍,길동");
    UNIT_EQ_LONG(r, BOARD_OK, report_write_members_csv(&store, fp));
    rewind(fp);
    got = fread(buf, sizeof(char), sizeof(buf) - 1, fp);
    buf[got] = '\0';
    fclose(fp);
    UNIT_TRUE(r, strncmp(buf, "id,login_id,nickname,email,role,active\n", 39) == 0);
    UNIT_TRUE(r, strstr(buf, ",admin,관리자,admin@example.com,ADMIN,1\n") != NULL);
    UNIT_TRUE(r, strstr(buf, ",user1,\"홍,길동\",user1@example.com,USER,1\n") != NULL);
    board_store_destroy(&store);
}

static void test_report_top_category(struct unit_runner *r)
{
    struct board_store store = { 0 };
    UNIT_TRUE(r, setup(&store, "/tmp"));
    UNIT_EQ_LONG(r, store.posts[1].category_id, report_top_category(&store));
    store.posts[1].status = POST_DELETED;
    store.posts[3].status = POST_DELETED;
    UNIT_EQ_LONG(r, store.posts[0].category_id, report_top_category(&store));
    board_store_destroy(&store);
}

static void test_report_daily_counts(struct unit_runner *r)
{
    struct board_store store = { 0 };
    long counts[3] = { 0, 0, 0 };
    const time_t base = (time_t)(20000L * TEST_DAY);
    UNIT_TRUE(r, setup(&store, "/tmp"));
    store.posts[0].created_at = base + 10;
    store.posts[1].created_at = base + TEST_DAY + 5;
    store.posts[2].created_at = base + TEST_DAY + 50;
    store.posts[3].created_at = base - 1;
    UNIT_EQ_LONG(r, 3, report_daily_counts(&store, base, 3, counts, 3));
    UNIT_EQ_LONG(r, 1, counts[0]);
    UNIT_EQ_LONG(r, 2, counts[1]);
    UNIT_EQ_LONG(r, 0, counts[2]);
    board_store_destroy(&store);
}

void file_tests(struct unit_runner *r)
{
    unit_run(r, "attachment_store_and_preview", test_attachment_store_and_preview);
    unit_run(r, "attachment_rejects_extension", test_attachment_rejects_extension);
    unit_run(r, "attachment_rejects_path", test_attachment_rejects_path);
    unit_run(r, "attachment_rejects_large", test_attachment_rejects_large);
    unit_run(r, "report_collect", test_report_collect);
    unit_run(r, "report_members_csv", test_report_members_csv);
    unit_run(r, "report_top_category", test_report_top_category);
    unit_run(r, "report_daily_counts", test_report_daily_counts);
}
