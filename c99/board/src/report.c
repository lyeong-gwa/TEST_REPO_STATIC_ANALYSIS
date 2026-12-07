/* report.c - 관리자 통계, 회원 CSV, 월간 리포트(레거시 형식) */
#include <errno.h>
#include <stdarg.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#include "../include/board/member.h"
#include "../include/board/report.h"
#include "../include/board/text.h"

#define REPORT_DAY_SECONDS 86400L
#define REPORT_FIELD_MAX 256

struct report_totals {
    long posts;
    long comments;
    long likes;
    long views;
};

board_status report_collect(const struct board_store *store, board_stats_t *out)
{
    size_t i;
    memset(out, 0, sizeof(*out));
    out->members = (long)store->member_count;
    for (i = 0; i < store->member_count; i++) {
        if (store->members[i].active) {
            out->active_members++;
        }
    }
    for (i = 0; i < store->post_count; i++) {
        const struct post *post = &store->posts[i];
        if (post->status == POST_DELETED) {
            continue;
        }
        out->posts++;
        if (post->status == POST_HIDDEN) {
            out->hidden_posts++;
        }
        out->likes += post->like_count;
        out->views += post->view_count;
    }
    for (i = 0; i < store->comment_count; i++) {
        if (!store->comments[i].deleted) {
            out->comments++;
        }
    }
    out->attachments = (long)store->attachment_count;
    return BOARD_OK;
}

/* 공개 글이 가장 많은 분류의 id (글이 없으면 0) */
long report_top_category(const struct board_store *store)
{
    size_t n = store->category_count;
    size_t best = 0;
    size_t i;
    size_t j;
    long best_id = 0;
    int *counts = NULL;
    if (n == 0) {
        return 0;
    }
    // [GoodCode][MEM-11] sizeof 로 원소 크기를 지정
    counts = calloc(n, sizeof(*counts));
    if (counts == NULL) {
        return 0;
    }
    for (i = 0; i < store->post_count; i++) {
        if (store->posts[i].status != POST_PUBLISHED) {
            continue;
        }
        for (j = 0; j < n; j++) {
            if (store->categories[j].id == store->posts[i].category_id) {
                counts[j]++;
            }
        }
    }
    for (j = 1; j < n; j++) {
        if (counts[j] > counts[best]) {
            best = j;
        }
    }
    if (counts[best] > 0) {
        best_id = store->categories[best].id;
    }
    free(counts);
    return best_id;
}

/* day_start 부터 days 일 동안 날짜별 공개 글 수. counts[0] 이 첫날 */
size_t report_daily_counts(const struct board_store *store, time_t day_start, int days, long *counts, size_t cap)
{
    size_t span = cap;
    size_t i;
    if (days < 0) {
        return 0;
    }
    if ((size_t)days < span) {
        span = (size_t)days;
    }
    memset(counts, 0, span * sizeof(*counts));
    for (i = 0; i < store->post_count; i++) {
        const struct post *post = &store->posts[i];
        long diff = (long)(post->created_at - day_start);
        size_t day;
        if (post->status != POST_PUBLISHED || diff < 0) {
            continue;
        }
        day = (size_t)(diff / REPORT_DAY_SECONDS);
        if (day < span) {
            counts[day]++;
        }
    }
    return span;
}

board_status report_write_members_csv(const struct board_store *store, FILE *out)
{
    char nickname[REPORT_FIELD_MAX] = "";
    char email[REPORT_FIELD_MAX] = "";
    size_t i;
    if (fputs("id,login_id,nickname,email,role,active\n", out) == EOF) {
        return BOARD_ERR_IO;
    }
    for (i = 0; i < store->member_count; i++) {
        const struct member *member = &store->members[i];
        text_csv_escape(nickname, sizeof(nickname), member->nickname);
        text_csv_escape(email, sizeof(email), member->email);
        if (fprintf(out, "%ld,%s,%s,%s,%s,%d\n", member->id, member->login_id, nickname, email,
                    member_role_name(member->role), member->active) < 0) {
            return BOARD_ERR_IO;
        }
    }
    return BOARD_OK;
}

board_status report_export_members(const struct board_store *store, const char *path, long *bytes_written)
{
    board_status status;
    FILE *fp = fopen(path, "w");
    if (fp == NULL) {
        return BOARD_ERR_IO;
    }
    status = report_write_members_csv(store, fp);
    // [GoodCode][RES-05] 크기는 닫기 전에 구하고, 닫은 뒤에는 포인터를 쓰지 않음
    *bytes_written = ftell(fp);
    if (fclose(fp) != 0) {
        status = BOARD_ERR_IO;
    }
    return status;
}

/* "2026-11" 형식 */
board_status report_parse_month(const char *text, struct report_month *out)
{
    char *end = NULL;
    const char *month_text;
    long year;
    long month;
    if (text == NULL || out == NULL) {
        return BOARD_ERR_INVALID;
    }
    errno = 0;
    year = strtol(text, &end, 10);
    if (errno != 0 || end == text || *end != '-') {
        return BOARD_ERR_INVALID;
    }
    month_text = end + 1;
    // [GoodCode][API-09] 10진법으로 해석
    month = (long)strtoul(month_text, &end, 10);
    if (errno != 0 || end == month_text || *end != '\0' || year < 2000 || year > 9999 || month < 1 || month > 12) {
        return BOARD_ERR_INVALID;
    }
    out->year = (int)year;
    out->month = (int)month;
    return BOARD_OK;
}

/* 그레고리력 날짜 -> 1970-01-01 부터의 일수 (UTC, 시간대와 무관) */
static long days_from_civil(long year, long month, long day)
{
    long era;
    long yoe;
    long doy;
    long doe;
    if (month <= 2) {
        year -= 1;
    }
    era = year / 400;
    yoe = year - era * 400;
    if (month > 2) {
        doy = (153 * (month - 3) + 2) / 5 + day - 1;
    } else {
        doy = (153 * (month + 9) + 2) / 5 + day - 1;
    }
    doe = yoe * 365 + yoe / 4 - yoe / 100 + doy;
    return era * 146097 + doe - 719468;
}

static char *report_month_label(const struct report_month *month)
{
    size_t cap = 32;
    char *label = malloc(cap * sizeof(char));
    if (label != NULL) {
        snprintf(label, cap, "%04d년 %02d월", month->year, month->month);
    }
    // [GoodCode][MEM-08] 동적 할당한 버퍼를 반환 (호출자가 free)
    return label;
}

static int report_appendf(FILE *fp, const char *fmt, ...)
{
    va_list args;
    int written;
    // [GoodCode][VAR-02] 사용 전에 va_start 로 초기화
    va_start(args, fmt);
    written = vfprintf(fp, fmt, args);
    va_end(args);
    return written;
}

board_status report_write_monthly(const struct board_store *store, const char *path, const struct report_month *month,
                                  int include_likes)
{
    char *label = report_month_label(month);
    char line[BOARD_LINE_MAX] = "";
    char check[BOARD_LINE_MAX] = "";
    time_t from;
    time_t to;
    board_status status = BOARD_OK;
    size_t i;
    FILE *fp;
    // [GoodCode][OOP-18] 구조체의 모든 멤버를 선언과 함께 0 으로 초기화
    struct report_totals totals = { 0, 0, 0, 0 };
    if (label == NULL) {
        return BOARD_ERR_NO_MEMORY;
    }
    from = (time_t)(days_from_civil(month->year, month->month, 1) * REPORT_DAY_SECONDS);
    if (month->month == 12) {
        to = (time_t)(days_from_civil(month->year + 1, 1, 1) * REPORT_DAY_SECONDS);
    } else {
        to = (time_t)(days_from_civil(month->year, month->month + 1, 1) * REPORT_DAY_SECONDS);
    }
    totals.posts = 0;
    totals.comments = 0;
    totals.views = 0;
    for (i = 0; i < store->post_count; i++) {
        const struct post *post = &store->posts[i];
        if (post->status == POST_DELETED || post->created_at < from || post->created_at >= to) {
            continue;
        }
        totals.posts++;
        totals.views += post->view_count;
        totals.likes += post->like_count;
    }
    for (i = 0; i < store->comment_count; i++) {
        const struct comment *comment = &store->comments[i];
        if (!comment->deleted && comment->created_at >= from && comment->created_at < to) {
            totals.comments++;
        }
    }
    fp = fopen(path, "w+");
    if (fp == NULL) {
        status = BOARD_ERR_IO;
    } else {
        report_appendf(fp, "# 월간 게시판 리포트 %s\n", label);
        /* 머리줄이 제대로 써졌는지 다시 읽어 확인한다 */
        // [GoodCode][API-12] 읽기 전에 fseek 로 파일 처음으로 이동
        fseek(fp, 0L, SEEK_SET);
        if (fgets(check, (int)sizeof(check), fp) == NULL || check[0] != '#') {
            status = BOARD_ERR_IO;
        }
        fseek(fp, 0L, SEEK_END);
        // [GoodCode][API-08] 한 번의 snprintf 로 만들고 대상 버퍼를 소스로 쓰지 않음
        snprintf(line, sizeof(line), "posts,%ld,comments,%ld,views,%ld", totals.posts, totals.comments,
                 totals.views);
        report_appendf(fp, "%s\n", line);
        report_appendf(fp, "%s", REPORT_SECTION(include_likes, "## 좋아요\n"));
        if (include_likes) {
            report_appendf(fp, "likes,%ld\n", totals.likes);
        }
        if (fclose(fp) != 0) {
            status = BOARD_ERR_IO;
        }
    }
    free(label);
    return status;
}
