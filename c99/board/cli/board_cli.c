/*
 * board_cli.c - 게시판 코어 관리 도구
 *
 * 실행할 때마다 데모 데이터(board_seed_demo)로 메모리 저장소를 만들고 명령 하나를 수행한다.
 * 운영 서버에서는 같은 라이브러리(libboard.a)를 웹 계층이 링크해서 쓴다.
 */
#include <stdarg.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#include "../include/board/attachment.h"
#include "../include/board/audit.h"
#include "../include/board/board.h"
#include "../include/board/category.h"
#include "../include/board/comment.h"
#include "../include/board/member.h"
#include "../include/board/notify.h"
#include "../include/board/ops_tools.h"
#include "../include/board/post.h"
#include "../include/board/report.h"
#include "../include/board/search.h"
#include "../include/board/text.h"

#define CLI_DEFAULT_UPLOAD_DIR "/tmp"
#define CLI_DEFAULT_MAILER "/usr/sbin/sendmail"
#define CLI_LIST_MAX 100
#define CLI_PRINT_BANNER(kind) printf("board-cli %s (%s build)\n", BOARD_VERSION, kind)
#ifdef NDEBUG
#define CLI_BUILD_KIND "release"
#else
#define CLI_BUILD_KIND "debug"
#endif

struct cli_context {
    struct board_store store;
    struct notify_center notify;
    struct audit_log audit;
    struct keyword_stats keywords;
};

static int cli_fail(const char *fmt, ...)
{
    va_list args;
    fputs("board-cli: ", stderr);
    // [GoodCode][VAR-02] va_start 로 초기화한 뒤 사용
    va_start(args, fmt);
    vfprintf(stderr, fmt, args);
    va_end(args);
    fputc('\n', stderr);
    return EXIT_FAILURE;
}

static void usage(void)
{
    puts("usage: board-cli <command> [args]");
    puts("  demo                     데모 데이터 요약");
    puts("  list [page] [size]       글 목록");
    puts("  page <page>              글 목록 (기본 크기)");
    puts("  show <post-id>           글 보기");
    puts("  comments <post-id>       댓글 보기");
    puts("  search <keyword>         검색");
    puts("  stats                    통계");
    puts("  attach <post-id> <file>  첨부 등록 후 미리보기");
    puts("  purge <attachment-id>    첨부 삭제");
    puts("  checksum <attachment-id> 첨부 체크섬");
    puts("  sniff <attachment-id>    첨부 형식 추정");
    puts("  export <csv-path>        회원 CSV 내보내기");
    puts("  monthly <path> <YYYY-MM> 월간 리포트");
    puts("  mail <login-id>          알림 메일 발송");
    puts("  audit <path>             감사 로그 기록");
    puts("  audit-ship <program>     감사 로그를 수집기로 전달");
    puts("  snapshot <path>          스냅샷 시각 기록");
    puts("  info <path>              스냅샷 머리말 보기");
}

static void print_posts(const struct board_store *store, const struct post **items, size_t count, long total)
{
    char line[BOARD_LINE_MAX] = "";
    size_t i;
    for (i = 0; i < count; i++) {
        post_headline(store, items[i], line, sizeof(line));
        printf("%4ld  %s\n", items[i]->id, line);
    }
    printf("(%lu/%ld)\n", (unsigned long)count, total);
}

static int cmd_demo(struct cli_context *ctx)
{
    const struct post *items[CLI_LIST_MAX] = { NULL };
    const struct category *categories[CATEGORY_DEFAULT_COUNT] = { NULL };
    struct search_hit hits[5] = { { NULL, 0, "" } };
    board_stats_t stats = { 0 };
    long total = 0;
    size_t count;
    size_t i;
    // [GoodCode][PRE-04] 지시자는 매크로 밖에서 처리하고 결과 매크로만 인수로 넘김
    CLI_PRINT_BANNER(CLI_BUILD_KIND);
    count = category_list_sorted(&ctx->store, categories, CATEGORY_DEFAULT_COUNT);
    for (i = 0; i < count; i++) {
        printf("분류 %-8s %s\n", categories[i]->code, categories[i]->name);
    }
    count = post_list_recent(&ctx->store, items, CLI_LIST_MAX, &total);
    print_posts(&ctx->store, items, count, total);
    count = search_posts(&ctx->store, "검색", NULL, hits, 5);
    for (i = 0; i < count; i++) {
        printf("검색 %ld점 %s\n", (long)hits[i].score, hits[i].snippet);
    }
    report_collect(&ctx->store, &stats);
    printf("회원 %ld, 글 %ld, 댓글 %ld\n", stats.members, stats.posts, stats.comments);
    return EXIT_SUCCESS;
}

static int cmd_list(struct cli_context *ctx, const char *page_text, const char *size_text)
{
    const struct post *items[CLI_LIST_MAX] = { NULL };
    struct board_page page = paging_parse(page_text, size_text);
    long total = 0;
    size_t count = post_list(&ctx->store, &page, NULL, items, CLI_LIST_MAX, &total);
    print_posts(&ctx->store, items, count, total);
    printf("page %d/%d\n", page.page, paging_total_pages(total, page.size));
    return EXIT_SUCCESS;
}

static int cmd_page(struct cli_context *ctx, const char *page_text)
{
    const struct post *items[CLI_LIST_MAX] = { NULL };
    long total = 0;
    size_t count;
    // [GoodCode][OOP-18] 구조체를 선언과 함께 초기화
    struct board_page page = { 1, BOARD_PAGE_SIZE_DEFAULT };
    page.page = (int)paging_parse_id(page_text);
    if (page.page <= 0) {
        page.page = 1;
    }
    if (page.size <= 0 || page.size > BOARD_PAGE_SIZE_MAX) {
        page.size = BOARD_PAGE_SIZE_DEFAULT;
    }
    count = post_list(&ctx->store, &page, NULL, items, CLI_LIST_MAX, &total);
    print_posts(&ctx->store, items, count, total);
    return EXIT_SUCCESS;
}

static int cmd_show(struct cli_context *ctx, const char *id_text)
{
    const struct post *post = post_view(&ctx->store, paging_parse_id(id_text));
    if (post == NULL) {
        return cli_fail("post %s not found", id_text);
    }
    printf("%s\n%s\n태그: %s\n조회 %d, 좋아요 %d\n", post->title, post->content, post->tags, post->view_count,
           post->like_count);
    return EXIT_SUCCESS;
}

static int cmd_comments(struct cli_context *ctx, const char *id_text)
{
    const struct comment *items[CLI_LIST_MAX] = { NULL };
    size_t count = comment_list(&ctx->store, paging_parse_id(id_text), items, CLI_LIST_MAX);
    size_t i;
    for (i = 0; i < count; i++) {
        char *label = comment_author_label(&ctx->store, items[i]);
        const char *indent = "";
        if (items[i]->parent_id != 0) {
            indent = "  ";
        }
        if (items[i]->deleted) {
            printf("%s- %s: (삭제된 댓글)\n", indent, label);
        } else {
            printf("%s- %s: %s\n", indent, label, items[i]->content);
        }
        free(label);
    }
    return EXIT_SUCCESS;
}

static int cmd_search(struct cli_context *ctx, const char *keyword)
{
    struct search_hit hits[CLI_LIST_MAX] = { { NULL, 0, "" } };
    size_t count = search_posts(&ctx->store, keyword, NULL, hits, CLI_LIST_MAX);
    size_t i;
    search_record_keyword(&ctx->keywords, keyword);
    for (i = 0; i < count; i++) {
        printf("%4ld  %d점  %s\n", hits[i].post->id, hits[i].score, hits[i].snippet);
    }
    printf("(%lu건)\n", (unsigned long)count);
    return EXIT_SUCCESS;
}

static int cmd_stats(struct cli_context *ctx)
{
    board_stats_t stats = { 0 };
    const struct category *top = NULL;
    report_collect(&ctx->store, &stats);
    top = category_find(&ctx->store, report_top_category(&ctx->store));
    printf("회원 %ld (활성 %ld)\n글 %ld (숨김 %ld)\n댓글 %ld\n첨부 %ld\n좋아요 %ld\n조회 %ld\n", stats.members,
           stats.active_members, stats.posts, stats.hidden_posts, stats.comments, stats.attachments, stats.likes,
           stats.views);
    if (top != NULL) {
        printf("가장 활발한 분류: %s\n", top->name);
    }
    return EXIT_SUCCESS;
}

static int read_file(const char *path, unsigned char **data, size_t *length)
{
    FILE *fp = fopen(path, "rb");
    unsigned char *buffer = NULL;
    size_t got;
    if (fp == NULL) {
        return 0;
    }
    buffer = malloc((size_t)ATTACHMENT_MAX_BYTES * sizeof(*buffer));
    if (buffer == NULL) {
        fclose(fp);
        return 0;
    }
    got = fread(buffer, sizeof(*buffer), (size_t)ATTACHMENT_MAX_BYTES, fp);
    fclose(fp);
    *data = buffer;
    *length = got;
    return 1;
}

static int cmd_attach(struct cli_context *ctx, const char *post_text, const char *file_path)
{
    unsigned char *data = NULL;
    size_t length = 0;
    struct attachment_blob *blob = NULL;
    const char *name = strrchr(file_path, '/');
    long id = 0;
    board_status status;
    if (name == NULL) {
        name = file_path;
    } else {
        name++;
    }
    if (!read_file(file_path, &data, &length)) {
        return cli_fail("cannot read %s", file_path);
    }
    status = attachment_store(&ctx->store, paging_parse_id(post_text), name, data, length, &id);
    free(data);
    if (status != BOARD_OK) {
        return cli_fail("attach failed: %s", board_status_text(status));
    }
    status = attachment_preview(&ctx->store, id, 64, &blob);
    if (status == BOARD_OK) {
        printf("첨부 %ld: %lu바이트 중 앞 %lu바이트 확인\n", id, (unsigned long)length, (unsigned long)blob->length);
        attachment_blob_free(blob);
    }
    return EXIT_SUCCESS;
}

static int cmd_purge(struct cli_context *ctx, const char *id_text)
{
    char err[BOARD_LINE_MAX] = "";
    if (attachment_remove(&ctx->store, paging_parse_id(id_text), err, sizeof(err)) != BOARD_OK) {
        return cli_fail("%s", err);
    }
    puts("삭제했습니다.");
    return EXIT_SUCCESS;
}

static int cmd_checksum(struct cli_context *ctx, const char *id_text)
{
    long sum = attachment_checksum(&ctx->store, paging_parse_id(id_text));
    if (sum < 0) {
        return cli_fail("attachment %s not readable", id_text);
    }
    printf("%ld\n", sum);
    return EXIT_SUCCESS;
}

static int cmd_sniff(struct cli_context *ctx, const char *id_text)
{
    const char *type = attachment_sniff_type(&ctx->store, paging_parse_id(id_text));
    if (type == NULL) {
        return cli_fail("attachment %s not readable", id_text);
    }
    puts(type);
    return EXIT_SUCCESS;
}

static int cmd_export(struct cli_context *ctx, const char *path)
{
    long bytes = 0;
    if (report_export_members(&ctx->store, path, &bytes) != BOARD_OK) {
        return cli_fail("cannot write %s", path);
    }
    printf("%s (%ld bytes)\n", path, bytes);
    return EXIT_SUCCESS;
}

static int cmd_monthly(struct cli_context *ctx, const char *path, const char *month_text)
{
    struct report_month month = { 0, 0 };
    if (report_parse_month(month_text, &month) != BOARD_OK) {
        return cli_fail("bad month %s (YYYY-MM)", month_text);
    }
    if (report_write_monthly(&ctx->store, path, &month, BOARD_ENABLE_LIKES) != BOARD_OK) {
        return cli_fail("cannot write %s", path);
    }
    puts(path);
    return EXIT_SUCCESS;
}

static int cmd_mail(struct cli_context *ctx, const char *login_id)
{
    const struct member *member = member_find_login(&ctx->store, login_id);
    const char *body = "새 댓글이 달렸습니다. 게시판에서 확인해 주세요.";
    if (member == NULL) {
        return cli_fail("member %s not found", login_id);
    }
    if (notify_send_mail(&ctx->notify, member->email, member->nickname, body) != BOARD_OK) {
        if (notify_spool("board-mail.spool", member->email, body) != BOARD_OK) {
            return cli_fail("mail failed for %s", login_id);
        }
        puts("메일 프로그램이 없어 스풀에 저장했습니다.");
    }
    return EXIT_SUCCESS;
}

static int cmd_audit(struct cli_context *ctx, const char *path)
{
    long lines;
    audit_recordf(&ctx->audit, 1, "CLI_AUDIT", "path=%s", path);
    if (audit_flush(&ctx->audit, path) != BOARD_OK) {
        return cli_fail("cannot write %s", path);
    }
    lines = audit_append_count(path, "# flushed by board-cli");
    printf("%s: %ld lines\n", path, lines);
    return EXIT_SUCCESS;
}

static int cmd_audit_ship(struct cli_context *ctx, const char *program)
{
    char text[BOARD_LINE_MAX] = "";
    audit_recordf(&ctx->audit, 1, "CLI_SHIP", "program=%s", program);
    snprintf(text, sizeof(text), "%ld\t%s\t%s\n", ctx->audit.events[0].id, ctx->audit.events[0].action,
             ctx->audit.events[0].target);
    if (audit_pipe_to(program, text) != BOARD_OK) {
        return cli_fail("cannot ship to %s", program);
    }
    return EXIT_SUCCESS;
}

static int cmd_snapshot(const char *path)
{
    if (board_snapshot_touch(path, BOARD_VERSION) != BOARD_OK) {
        return cli_fail("cannot update %s", path);
    }
    return EXIT_SUCCESS;
}

static int cmd_info(const char *path)
{
    char header[BOARD_LINE_MAX] = "";
    if (board_snapshot_version(path, header, sizeof(header)) != BOARD_OK) {
        return cli_fail("cannot read %s", path);
    }
    puts(header);
    return EXIT_SUCCESS;
}

static int dispatch(struct cli_context *ctx, int argc, char **argv)
{
    const char *cmd = argv[1];
    const char *arg1 = NULL;
    const char *arg2 = NULL;
    if (argc > 2) {
        arg1 = argv[2];
    }
    if (argc > 3) {
        arg2 = argv[3];
    }
    if (strcmp(cmd, "demo") == 0) {
        return cmd_demo(ctx);
    }
    if (strcmp(cmd, "list") == 0) {
        return cmd_list(ctx, arg1, arg2);
    }
    if (strcmp(cmd, "search") == 0 && arg1 != NULL) {
        return cmd_search(ctx, arg1);
    }
    if (strcmp(cmd, "stats") == 0) {
        return cmd_stats(ctx);
    }
    if (arg1 == NULL) {
        usage();
        return cli_fail("missing argument for %s", cmd);
    }
    if (strcmp(cmd, "page") == 0) {
        return cmd_page(ctx, arg1);
    }
    if (strcmp(cmd, "show") == 0) {
        return cmd_show(ctx, arg1);
    }
    if (strcmp(cmd, "comments") == 0) {
        return cmd_comments(ctx, arg1);
    }
    if (strcmp(cmd, "attach") == 0 && arg2 != NULL) {
        return cmd_attach(ctx, arg1, arg2);
    }
    if (strcmp(cmd, "purge") == 0) {
        return cmd_purge(ctx, arg1);
    }
    if (strcmp(cmd, "checksum") == 0) {
        return cmd_checksum(ctx, arg1);
    }
    if (strcmp(cmd, "sniff") == 0) {
        return cmd_sniff(ctx, arg1);
    }
    if (strcmp(cmd, "export") == 0) {
        return cmd_export(ctx, arg1);
    }
    if (strcmp(cmd, "monthly") == 0 && arg2 != NULL) {
        return cmd_monthly(ctx, arg1, arg2);
    }
    if (strcmp(cmd, "mail") == 0) {
        return cmd_mail(ctx, arg1);
    }
    if (strcmp(cmd, "audit") == 0) {
        return cmd_audit(ctx, arg1);
    }
    if (strcmp(cmd, "audit-ship") == 0) {
        return cmd_audit_ship(ctx, arg1);
    }
    if (strcmp(cmd, "snapshot") == 0) {
        return cmd_snapshot(arg1);
    }
    if (strcmp(cmd, "ops") == 0) {
        return ops_run_all(arg1);
    }
    if (strcmp(cmd, "info") == 0) {
        return cmd_info(arg1);
    }
    usage();
    return cli_fail("unknown command %s", cmd);
}

int main(int argc, char **argv)
{
    static struct cli_context ctx = { 0 };
    const char *upload_dir = getenv("BOARD_UPLOAD_DIR");
    const char *mailer = getenv("BOARD_MAILER");
    int rc;
    if (argc < 2) {
        usage();
        return EXIT_FAILURE;
    }
    if (upload_dir == NULL) {
        upload_dir = CLI_DEFAULT_UPLOAD_DIR;
    }
    if (mailer == NULL) {
        mailer = CLI_DEFAULT_MAILER;
    }
    if (board_store_init(&ctx.store, upload_dir) != BOARD_OK || board_seed_demo(&ctx.store) != BOARD_OK) {
        return cli_fail("cannot prepare demo data");
    }
    notify_init(&ctx.notify, mailer);
    audit_init(&ctx.audit);
    rc = dispatch(&ctx, argc, argv);
    audit_destroy(&ctx.audit);
    notify_destroy(&ctx.notify);
    board_store_destroy(&ctx.store);
    return rc;
}
