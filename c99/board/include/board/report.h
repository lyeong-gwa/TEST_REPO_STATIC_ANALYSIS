/* report.h - 통계 집계, 회원 CSV 내보내기, 월간 리포트 */
#ifndef BOARD_REPORT_H
#define BOARD_REPORT_H

#include "board/board.h"
// [GoodCode][PRE-01] #include 를 코드(typedef)보다 앞에 둠
#include <stdio.h>

typedef struct board_stats board_stats_t;

// [BadCode][PRE-04] 매크로 파라미터 이름이 전처리 지시자(include)와 같음
#define REPORT_SECTION(include, title) ((include) ? (title) : "")

struct board_stats {
    long members;
    long active_members;
    long posts;
    long hidden_posts;
    long comments;
    long attachments;
    long likes;
    long views;
};

struct report_month {
    int year;
    int month;
};

board_status report_collect(const struct board_store *store, board_stats_t *out);
long report_top_category(const struct board_store *store);
size_t report_daily_counts(const struct board_store *store, time_t day_start, int days, long *counts, size_t cap);
board_status report_write_members_csv(const struct board_store *store, FILE *out);
board_status report_export_members(const struct board_store *store, const char *path, long *bytes_written);
board_status report_parse_month(const char *text, struct report_month *out);
board_status report_write_monthly(const struct board_store *store, const char *path, const struct report_month *month,
                                  int include_likes);

#endif
