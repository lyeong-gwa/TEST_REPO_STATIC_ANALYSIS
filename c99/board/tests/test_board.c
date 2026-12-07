/* test_board.c - 회원, 분류, 글, 댓글, 알림, 검색, 감사 로그 */
#include <stdio.h>
#include <string.h>

#include "../include/board/audit.h"
#include "../include/board/board.h"
#include "../include/board/category.h"
#include "../include/board/comment.h"
#include "../include/board/member.h"
#include "../include/board/notify.h"
#include "../include/board/post.h"
#include "../include/board/search.h"
#include "unit.h"

#define TEST_LIST_MAX 32

static int setup(struct board_store *store)
{
    return board_store_init(store, "/tmp") == BOARD_OK && board_seed_demo(store) == BOARD_OK;
}

static long member_id(const struct board_store *store, const char *login_id)
{
    const struct member *member = member_find_login(store, login_id);
    long id = 0;
    if (member != NULL) {
        id = member->id;
    }
    return id;
}

static void test_join_and_login(struct unit_runner *r)
{
    struct board_store store = { 0 };
    long id = 0;
    long logged = 0;
    UNIT_TRUE(r, setup(&store));
    UNIT_EQ_LONG(r, BOARD_OK, member_join(&store, "NewUser", "새회원", "new@example.com", "secret123", &id));
    UNIT_EQ_STR(r, "newuser", member_find(&store, id)->login_id);
    UNIT_EQ_LONG(r, BOARD_OK, member_login(&store, "newuser", "secret123", &logged));
    UNIT_EQ_LONG(r, id, logged);
    board_store_destroy(&store);
}

static void test_join_duplicate(struct unit_runner *r)
{
    struct board_store store = { 0 };
    UNIT_TRUE(r, setup(&store));
    UNIT_EQ_LONG(r, BOARD_ERR_DUPLICATE, member_join(&store, "USER1", "중복", "dup@example.com", "secret123", NULL));
    board_store_destroy(&store);
}

static void test_join_validation(struct unit_runner *r)
{
    struct board_store store = { 0 };
    UNIT_TRUE(r, setup(&store));
    UNIT_EQ_LONG(r, BOARD_ERR_INVALID, member_join(&store, "abc", "짧은아이디", "a@example.com", "secret123", NULL));
    UNIT_EQ_LONG(r, BOARD_ERR_INVALID, member_join(&store, "user9", "메일오류", "no-at-sign", "secret123", NULL));
    UNIT_EQ_LONG(r, BOARD_ERR_INVALID, member_join(&store, "user9", "비번오류", "u9@example.com", "short1", NULL));
    UNIT_EQ_LONG(r, BOARD_ERR_INVALID, member_join(&store, "user 9", "공백", "u9@example.com", "secret123", NULL));
    UNIT_EQ_LONG(r, BOARD_ERR_INVALID, member_join(&store, "user9", "", "u9@example.com", "secret123", NULL));
    board_store_destroy(&store);
}

static void test_login_wrong_password(struct unit_runner *r)
{
    struct board_store store = { 0 };
    UNIT_TRUE(r, setup(&store));
    UNIT_EQ_LONG(r, BOARD_ERR_INVALID, member_login(&store, "user1", "password2", NULL));
    UNIT_EQ_LONG(r, BOARD_ERR_INVALID, member_login(&store, "nobody", "password1", NULL));
    board_store_destroy(&store);
}

static void test_change_role_requires_admin(struct unit_runner *r)
{
    struct board_store store = { 0 };
    long admin;
    long user1;
    long user2;
    UNIT_TRUE(r, setup(&store));
    admin = member_id(&store, "admin");
    user1 = member_id(&store, "user1");
    user2 = member_id(&store, "user2");
    UNIT_EQ_LONG(r, BOARD_ERR_FORBIDDEN, member_change_role(&store, user1, user2, ROLE_MANAGER));
    UNIT_EQ_LONG(r, BOARD_ERR_FORBIDDEN, member_change_role(&store, admin, admin, ROLE_USER));
    UNIT_EQ_LONG(r, BOARD_OK, member_change_role(&store, admin, user2, ROLE_MANAGER));
    UNIT_EQ_STR(r, "MANAGER", member_role_name(member_find(&store, user2)->role));
    board_store_destroy(&store);
}

static void test_suspended_cannot_login(struct unit_runner *r)
{
    struct board_store store = { 0 };
    long admin;
    long user1;
    UNIT_TRUE(r, setup(&store));
    admin = member_id(&store, "admin");
    user1 = member_id(&store, "user1");
    UNIT_EQ_LONG(r, BOARD_OK, member_set_active(&store, admin, user1, 0));
    UNIT_EQ_LONG(r, BOARD_ERR_FORBIDDEN, member_login(&store, "user1", "password1", NULL));
    UNIT_EQ_LONG(r, BOARD_ERR_FORBIDDEN, post_create(&store, user1, "free", "정지 중", "글을 쓸 수 없어야 합니다", "", NULL));
    board_store_destroy(&store);
}

static void test_category_permissions(struct unit_runner *r)
{
    struct board_store store = { 0 };
    const struct category *notice;
    UNIT_TRUE(r, setup(&store));
    notice = category_find_code(&store, "notice");
    UNIT_TRUE(r, notice != NULL);
    UNIT_TRUE(r, !category_can_write(notice, ROLE_USER));
    UNIT_TRUE(r, category_can_write(notice, ROLE_MANAGER));
    UNIT_TRUE(r, !category_can_write(category_find_code(&store, "archive"), ROLE_ADMIN));
    UNIT_TRUE(r, category_find_code(&store, "nothing") == NULL);
    board_store_destroy(&store);
}

static void test_category_sorted(struct unit_runner *r)
{
    struct board_store store = { 0 };
    const struct category *items[CATEGORY_DEFAULT_COUNT] = { NULL };
    UNIT_TRUE(r, setup(&store));
    UNIT_EQ_LONG(r, CATEGORY_DEFAULT_COUNT, category_list_sorted(&store, items, CATEGORY_DEFAULT_COUNT));
    UNIT_EQ_STR(r, "notice", items[0]->code);
    UNIT_EQ_STR(r, "archive", items[3]->code);
    board_store_destroy(&store);
}

static void test_post_create_and_view(struct unit_runner *r)
{
    struct board_store store = { 0 };
    const struct post *post;
    long id = 0;
    UNIT_TRUE(r, setup(&store));
    UNIT_EQ_LONG(r, BOARD_OK, post_create(&store, member_id(&store, "user2"), "free", "<i>새</i> 글", "<script>x</script>본문",
                                          "c99, Make", &id));
    post = post_view(&store, id);
    UNIT_TRUE(r, post != NULL);
    UNIT_EQ_STR(r, "새 글", post->title);
    UNIT_EQ_STR(r, "x본문", post->content);
    UNIT_EQ_LONG(r, 1, post->view_count);
    UNIT_EQ_LONG(r, 0, post->notice);
    board_store_destroy(&store);
}

static void test_post_forbidden_word(struct unit_runner *r)
{
    struct board_store store = { 0 };
    UNIT_TRUE(r, setup(&store));
    UNIT_EQ_LONG(r, BOARD_ERR_INVALID,
                 post_create(&store, member_id(&store, "user1"), "free", "홍보", "Casino 가입하세요", "", NULL));
    UNIT_EQ_LONG(r, BOARD_ERR_INVALID, post_create(&store, member_id(&store, "user1"), "free", "", "제목 없음", "", NULL));
    board_store_destroy(&store);
}

static void test_post_too_many_links(struct unit_runner *r)
{
    struct board_store store = { 0 };
    const char *links = "http://a.kr http://b.kr http://c.kr http://d.kr http://e.kr http://f.kr";
    UNIT_TRUE(r, setup(&store));
    UNIT_EQ_LONG(r, BOARD_ERR_INVALID, post_create(&store, member_id(&store, "user1"), "free", "링크", links, "", NULL));
    board_store_destroy(&store);
}

static void test_post_notice_requires_manager(struct unit_runner *r)
{
    struct board_store store = { 0 };
    long id = 0;
    UNIT_TRUE(r, setup(&store));
    UNIT_EQ_LONG(r, BOARD_ERR_FORBIDDEN,
                 post_create(&store, member_id(&store, "user1"), "notice", "공지", "회원은 공지를 못 씀", "", NULL));
    UNIT_EQ_LONG(r, BOARD_OK, post_create(&store, member_id(&store, "admin"), "notice", "공지", "점검 안내", "", &id));
    UNIT_EQ_LONG(r, 1, post_find(&store, id)->notice);
    UNIT_EQ_LONG(r, BOARD_ERR_NOT_FOUND,
                 post_create(&store, member_id(&store, "admin"), "missing", "제목", "본문", "", NULL));
    board_store_destroy(&store);
}

static void test_post_update_only_author(struct unit_runner *r)
{
    struct board_store store = { 0 };
    long id = 0;
    UNIT_TRUE(r, setup(&store));
    UNIT_EQ_LONG(r, BOARD_OK, post_create(&store, member_id(&store, "user1"), "free", "원래 제목", "원래 본문", "", &id));
    UNIT_EQ_LONG(r, BOARD_ERR_FORBIDDEN, post_update(&store, member_id(&store, "user2"), id, "남의 글", "수정"));
    UNIT_EQ_LONG(r, BOARD_OK, post_update(&store, member_id(&store, "user1"), id, "고친 제목", "고친 본문"));
    UNIT_EQ_STR(r, "고친 제목", post_find(&store, id)->title);
    UNIT_EQ_STR(r, "고친 본문", post_find(&store, id)->content);
    board_store_destroy(&store);
}

static void test_post_delete_hides(struct unit_runner *r)
{
    struct board_store store = { 0 };
    const struct post *items[TEST_LIST_MAX] = { NULL };
    long id = 0;
    long before = 0;
    long after = 0;
    UNIT_TRUE(r, setup(&store));
    post_list_recent(&store, items, TEST_LIST_MAX, &before);
    UNIT_EQ_LONG(r, BOARD_OK, post_create(&store, member_id(&store, "user2"), "qna", "지울 글", "곧 지웁니다", "", &id));
    UNIT_EQ_LONG(r, BOARD_ERR_FORBIDDEN, post_delete(&store, member_id(&store, "user1"), id));
    UNIT_EQ_LONG(r, BOARD_OK, post_delete(&store, member_id(&store, "user2"), id));
    UNIT_EQ_LONG(r, BOARD_ERR_NOT_FOUND, post_delete(&store, member_id(&store, "user2"), id));
    UNIT_TRUE(r, post_view(&store, id) == NULL);
    post_list_recent(&store, items, TEST_LIST_MAX, &after);
    UNIT_EQ_LONG(r, before, after);
    board_store_destroy(&store);
}

static void test_post_hidden_by_manager(struct unit_runner *r)
{
    struct board_store store = { 0 };
    long id;
    UNIT_TRUE(r, setup(&store));
    id = store.posts[1].id;
    UNIT_EQ_LONG(r, BOARD_ERR_FORBIDDEN, post_set_hidden(&store, member_id(&store, "user2"), id, 1));
    UNIT_EQ_LONG(r, BOARD_OK, post_set_hidden(&store, member_id(&store, "admin"), id, 1));
    UNIT_TRUE(r, post_view(&store, id) == NULL);
    UNIT_EQ_LONG(r, BOARD_OK, post_set_hidden(&store, member_id(&store, "admin"), id, 0));
    UNIT_TRUE(r, post_view(&store, id) != NULL);
    board_store_destroy(&store);
}

static void test_post_like_once(struct unit_runner *r)
{
    struct board_store store = { 0 };
    long id;
    long user2;
    UNIT_TRUE(r, setup(&store));
    id = store.posts[0].id;
    user2 = member_id(&store, "user2");
    UNIT_EQ_LONG(r, BOARD_OK, post_like(&store, id, user2));
    UNIT_EQ_LONG(r, BOARD_ERR_DUPLICATE, post_like(&store, id, user2));
    UNIT_EQ_LONG(r, BOARD_OK, post_like(&store, id, member_id(&store, "user1")));
    UNIT_EQ_LONG(r, 2, post_find(&store, id)->like_count);
    UNIT_EQ_LONG(r, BOARD_ERR_NOT_FOUND, post_like(&store, 9999, user2));
    board_store_destroy(&store);
}

static void test_post_list_paging(struct unit_runner *r)
{
    struct board_store store = { 0 };
    const struct post *items[TEST_LIST_MAX] = { NULL };
    struct board_page page = paging_parse("2", "2");
    long total = 0;
    size_t count;
    UNIT_TRUE(r, setup(&store));
    count = post_list(&store, &page, NULL, items, TEST_LIST_MAX, &total);
    UNIT_EQ_LONG(r, 4, total);
    UNIT_EQ_LONG(r, 2, count);
    UNIT_EQ_STR(r, "첫 글입니다", items[1]->title);
    page = paging_parse("1", "2");
    count = post_list(&store, &page, NULL, items, TEST_LIST_MAX, &total);
    UNIT_EQ_LONG(r, 2, count);
    UNIT_EQ_STR(r, "게시판 이용 안내", items[0]->title);
    board_store_destroy(&store);
}

static void test_post_list_by_category(struct unit_runner *r)
{
    struct board_store store = { 0 };
    const struct post *items[TEST_LIST_MAX] = { NULL };
    struct board_page page = paging_parse(NULL, NULL);
    long total = 0;
    UNIT_TRUE(r, setup(&store));
    UNIT_EQ_LONG(r, 2, post_list(&store, &page, "free", items, TEST_LIST_MAX, &total));
    UNIT_EQ_LONG(r, 2, total);
    UNIT_EQ_LONG(r, 0, post_list(&store, &page, "nothing", items, TEST_LIST_MAX, &total));
    UNIT_EQ_LONG(r, 0, total);
    board_store_destroy(&store);
}

static void test_post_tags_normalized(struct unit_runner *r)
{
    struct board_store store = { 0 };
    long id = 0;
    UNIT_TRUE(r, setup(&store));
    UNIT_EQ_LONG(r, BOARD_OK, post_create(&store, member_id(&store, "user1"), "free", "태그", "태그 정리",
                                          " C99 , make,c99,, 게시판 ", &id));
    UNIT_EQ_STR(r, "c99,make,게시판", post_find(&store, id)->tags);
    board_store_destroy(&store);
}

static void test_post_headline(struct unit_runner *r)
{
    struct board_store store = { 0 };
    char line[BOARD_LINE_MAX] = "";
    UNIT_TRUE(r, setup(&store));
    post_view(&store, store.posts[1].id);
    post_headline(&store, &store.posts[1], line, sizeof(line));
    UNIT_EQ_STR(r, "[free] 첫 글입니다 (1)", line);
    board_store_destroy(&store);
}

static void test_post_list_recent(struct unit_runner *r)
{
    struct board_store store = { 0 };
    const struct post *items[TEST_LIST_MAX] = { NULL };
    long total = 0;
    UNIT_TRUE(r, setup(&store));
    UNIT_EQ_LONG(r, 4, post_list_recent(&store, items, TEST_LIST_MAX, &total));
    UNIT_EQ_STR(r, "게시판 이용 안내", items[0]->title);
    UNIT_EQ_STR(r, "검색 기능 후기", items[1]->title);
    board_store_destroy(&store);
}

static void test_comment_notifies(struct unit_runner *r)
{
    struct board_store store = { 0 };
    struct notify_center center = { 0 };
    long post_id;
    long top = 0;
    long user1;
    long user2;
    UNIT_TRUE(r, setup(&store));
    notify_init(&center, "/bin/false");
    user1 = member_id(&store, "user1");
    user2 = member_id(&store, "user2");
    post_id = store.posts[1].id;
    UNIT_EQ_LONG(r, BOARD_OK, comment_add(&store, &center, post_id, user2, 0, "  좋은 글이네요  ", &top));
    UNIT_EQ_STR(r, "좋은 글이네요", comment_find(&store, top)->content);
    UNIT_EQ_LONG(r, 1, notify_unread_count(&center, user1));
    UNIT_EQ_STR(r, "두번째회원 님이 '첫 글입니다' 글에 댓글을 남겼습니다", center.items[0].message);
    UNIT_EQ_LONG(r, BOARD_OK, comment_add(&store, &center, post_id, member_id(&store, "admin"), top, "동의합니다", NULL));
    UNIT_EQ_LONG(r, 2, notify_unread_count(&center, user1));
    UNIT_EQ_LONG(r, 1, notify_unread_count(&center, user2));
    UNIT_EQ_LONG(r, NOTIFY_REPLY, center.items[2].type);
    notify_destroy(&center);
    board_store_destroy(&store);
}

static void test_comment_reply_depth(struct unit_runner *r)
{
    struct board_store store = { 0 };
    long post_id;
    long top = 0;
    long reply = 0;
    UNIT_TRUE(r, setup(&store));
    post_id = store.posts[1].id;
    UNIT_EQ_LONG(r, BOARD_OK, comment_add(&store, NULL, post_id, member_id(&store, "user2"), 0, "댓글", &top));
    UNIT_EQ_LONG(r, BOARD_OK, comment_add(&store, NULL, post_id, member_id(&store, "user1"), top, "답글", &reply));
    UNIT_EQ_LONG(r, BOARD_ERR_INVALID,
                 comment_add(&store, NULL, post_id, member_id(&store, "user2"), reply, "답글의 답글", NULL));
    UNIT_EQ_LONG(r, BOARD_ERR_INVALID,
                 comment_add(&store, NULL, store.posts[0].id, member_id(&store, "user2"), top, "다른 글", NULL));
    UNIT_EQ_LONG(r, BOARD_ERR_INVALID, comment_add(&store, NULL, post_id, member_id(&store, "user2"), 0, "   ", NULL));
    board_store_destroy(&store);
}

static void test_comment_delete(struct unit_runner *r)
{
    struct board_store store = { 0 };
    long id = 0;
    UNIT_TRUE(r, setup(&store));
    UNIT_EQ_LONG(r, BOARD_OK, comment_add(&store, NULL, store.posts[1].id, member_id(&store, "user2"), 0, "지울 댓글", &id));
    UNIT_EQ_LONG(r, BOARD_ERR_FORBIDDEN, comment_delete(&store, member_id(&store, "user1"), id));
    UNIT_EQ_LONG(r, BOARD_OK, comment_delete(&store, member_id(&store, "admin"), id));
    UNIT_EQ_LONG(r, 1, comment_find(&store, id)->deleted);
    UNIT_EQ_LONG(r, BOARD_ERR_NOT_FOUND, comment_delete(&store, member_id(&store, "admin"), id));
    board_store_destroy(&store);
}

static void test_comment_list_order(struct unit_runner *r)
{
    struct board_store store = { 0 };
    const struct comment *items[TEST_LIST_MAX] = { NULL };
    long question;
    long top = 0;
    UNIT_TRUE(r, setup(&store));
    question = store.posts[2].id;
    UNIT_EQ_LONG(r, BOARD_OK, comment_add(&store, NULL, question, member_id(&store, "user1"), 0, "두 번째 댓글", &top));
    UNIT_EQ_LONG(r, 3, comment_list(&store, question, items, TEST_LIST_MAX));
    UNIT_EQ_STR(r, "첨부는 1MB 까지 가능합니다.", items[0]->content);
    UNIT_EQ_STR(r, "답변 감사합니다!", items[1]->content);
    UNIT_EQ_LONG(r, top, items[2]->id);
    board_store_destroy(&store);
}

static void test_notify_mark_read(struct unit_runner *r)
{
    struct notify_center center = { 0 };
    notify_init(&center, "/bin/false");
    UNIT_EQ_LONG(r, BOARD_OK, notify_push(&center, 7, NOTIFY_NOTICE, " 점검 공지 "));
    UNIT_EQ_LONG(r, BOARD_OK, notify_push(&center, 7, NOTIFY_COMMENT, "댓글"));
    UNIT_EQ_LONG(r, BOARD_OK, notify_push(&center, 8, NOTIFY_COMMENT, "다른 회원"));
    UNIT_EQ_STR(r, "점검 공지", center.items[0].message);
    UNIT_EQ_LONG(r, 2, notify_unread_count(&center, 7));
    UNIT_EQ_LONG(r, 2, notify_mark_all_read(&center, 7));
    UNIT_EQ_LONG(r, 0, notify_unread_count(&center, 7));
    UNIT_EQ_LONG(r, 1, notify_unread_count(&center, 8));
    notify_destroy(&center);
}

static void test_search_ranks_title_first(struct unit_runner *r)
{
    struct board_store store = { 0 };
    struct search_hit hits[TEST_LIST_MAX] = { { NULL, 0, "" } };
    size_t count;
    UNIT_TRUE(r, setup(&store));
    count = search_posts(&store, "첨부", NULL, hits, TEST_LIST_MAX);
    UNIT_EQ_LONG(r, 1, count);
    UNIT_EQ_LONG(r, 5, hits[0].score);
    count = search_posts(&store, "게시판", NULL, hits, TEST_LIST_MAX);
    UNIT_EQ_LONG(r, 2, count);
    UNIT_EQ_STR(r, "게시판 이용 안내", hits[0].post->title);
    UNIT_EQ_STR(r, "C 로 만든 [게시판] 코어를 써 보고 ...", hits[1].snippet);
    board_store_destroy(&store);
}

static void test_search_snippet_context(struct unit_runner *r)
{
    struct board_store store = { 0 };
    struct search_hit hits[TEST_LIST_MAX] = { { NULL, 0, "" } };
    long id = 0;
    UNIT_TRUE(r, setup(&store));
    UNIT_EQ_LONG(r, BOARD_OK, post_create(&store, member_id(&store, "user1"), "free", "긴 글",
                                          "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa keyword bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb", "", &id));
    UNIT_EQ_LONG(r, 1, search_posts(&store, "KEYWORD", NULL, hits, TEST_LIST_MAX));
    UNIT_EQ_STR(r, "...aaaaaaaaaaaaaaaaaaaaaaa [keyword] bbbbbbbbbbbbbbbbbbbbbbb...", hits[0].snippet);
    board_store_destroy(&store);
}

static void test_search_excludes_hidden(struct unit_runner *r)
{
    struct board_store store = { 0 };
    struct search_hit hits[TEST_LIST_MAX] = { { NULL, 0, "" } };
    struct search_options options = search_default_options();
    UNIT_TRUE(r, setup(&store));
    UNIT_EQ_LONG(r, BOARD_OK, post_set_hidden(&store, member_id(&store, "admin"), store.posts[3].id, 1));
    UNIT_EQ_LONG(r, 0, search_posts(&store, "후기", NULL, hits, TEST_LIST_MAX));
    options.include_hidden = 1;
    UNIT_EQ_LONG(r, 1, search_posts(&store, "후기", &options, hits, TEST_LIST_MAX));
    board_store_destroy(&store);
}

static void test_search_title_only_and_limit(struct unit_runner *r)
{
    struct board_store store = { 0 };
    struct search_hit hits[TEST_LIST_MAX] = { { NULL, 0, "" } };
    struct search_options options = search_default_options();
    UNIT_TRUE(r, setup(&store));
    options.title_only = 1;
    UNIT_EQ_LONG(r, 0, search_posts(&store, "질문", &options, hits, TEST_LIST_MAX));
    UNIT_EQ_LONG(r, 1, search_posts(&store, "질문", NULL, hits, TEST_LIST_MAX));
    options.title_only = 0;
    options.limit = 1;
    UNIT_EQ_LONG(r, 1, search_posts(&store, "글", &options, hits, TEST_LIST_MAX));
    board_store_destroy(&store);
}

static void test_search_popular(struct unit_runner *r)
{
    struct keyword_stats stats = { { { "", 0 } }, 0 };
    const struct keyword_count *top[3] = { NULL };
    search_record_keyword(&stats, "C99");
    search_record_keyword(&stats, "게시판");
    search_record_keyword(&stats, " c99 ");
    search_record_keyword(&stats, "   ");
    UNIT_EQ_LONG(r, 2, search_popular(&stats, top, 3));
    UNIT_EQ_STR(r, "c99", top[0]->keyword);
    UNIT_EQ_LONG(r, 2, top[0]->count);
}

static void test_audit_record(struct unit_runner *r)
{
    struct audit_log log = { 0 };
    audit_init(&log);
    UNIT_EQ_LONG(r, BOARD_OK, audit_record(&log, 1, "HIDE_POST", "post:9", "10.0.0.7"));
    UNIT_EQ_LONG(r, BOARD_OK, audit_recordf(&log, 1, "CHANGE_ROLE", "member:%d role:%s", 7, "MANAGER"));
    UNIT_EQ_LONG(r, BOARD_ERR_INVALID, audit_record(&log, 1, "", NULL, NULL));
    UNIT_EQ_LONG(r, 1, audit_count_action(&log, "CHANGE_ROLE"));
    UNIT_EQ_STR(r, "member:7 role:MANAGER", log.events[1].target);
    UNIT_EQ_STR(r, "10.0.0.7", log.events[0].client_ip);
    audit_destroy(&log);
}

static void test_status_text(struct unit_runner *r)
{
    UNIT_EQ_STR(r, "성공", board_status_text(BOARD_OK));
    UNIT_EQ_STR(r, "권한 없음", board_status_text(BOARD_ERR_FORBIDDEN));
}

void board_tests(struct unit_runner *r)
{
    unit_run(r, "member_join_and_login", test_join_and_login);
    unit_run(r, "member_join_duplicate", test_join_duplicate);
    unit_run(r, "member_join_validation", test_join_validation);
    unit_run(r, "member_login_wrong_password", test_login_wrong_password);
    unit_run(r, "member_change_role_requires_admin", test_change_role_requires_admin);
    unit_run(r, "member_suspended_cannot_login", test_suspended_cannot_login);
    unit_run(r, "category_permissions", test_category_permissions);
    unit_run(r, "category_sorted", test_category_sorted);
    unit_run(r, "post_create_and_view", test_post_create_and_view);
    unit_run(r, "post_forbidden_word", test_post_forbidden_word);
    unit_run(r, "post_too_many_links", test_post_too_many_links);
    unit_run(r, "post_notice_requires_manager", test_post_notice_requires_manager);
    unit_run(r, "post_update_only_author", test_post_update_only_author);
    unit_run(r, "post_delete_hides", test_post_delete_hides);
    unit_run(r, "post_hidden_by_manager", test_post_hidden_by_manager);
    unit_run(r, "post_like_once", test_post_like_once);
    unit_run(r, "post_list_paging", test_post_list_paging);
    unit_run(r, "post_list_by_category", test_post_list_by_category);
    unit_run(r, "post_tags_normalized", test_post_tags_normalized);
    unit_run(r, "post_headline", test_post_headline);
    unit_run(r, "post_list_recent", test_post_list_recent);
    unit_run(r, "comment_notifies", test_comment_notifies);
    unit_run(r, "comment_reply_depth", test_comment_reply_depth);
    unit_run(r, "comment_delete", test_comment_delete);
    unit_run(r, "comment_list_order", test_comment_list_order);
    unit_run(r, "notify_mark_read", test_notify_mark_read);
    unit_run(r, "search_ranks_title_first", test_search_ranks_title_first);
    unit_run(r, "search_snippet_context", test_search_snippet_context);
    unit_run(r, "search_excludes_hidden", test_search_excludes_hidden);
    unit_run(r, "search_title_only_and_limit", test_search_title_only_and_limit);
    unit_run(r, "search_popular", test_search_popular);
    unit_run(r, "audit_record", test_audit_record);
    unit_run(r, "status_text", test_status_text);
}
