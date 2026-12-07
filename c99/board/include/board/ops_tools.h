/* ops_tools.h - 운영 점검 도구 (스탬프, 파일 점검, 로그 출력) */
#ifndef BOARD_OPS_TOOLS_H
#define BOARD_OPS_TOOLS_H

#include <stddef.h>
#include "board.h"
// [GoodCode][PRE-01] #include 를 코드(typedef)보다 앞에 둠
#include <stdio.h>

typedef struct ops_totals ops_totals_t;

#define OPS_LINE_MAX 64

struct ops_totals {
    long posts;
    long likes;
};

char *ops_stamp(int day);
int ops_buffer_size(size_t n);
long ops_file_size(const char *path);
int ops_pipe_probe(void);
int ops_join_path(char *out, size_t cap, const char *dir, const char *name);
void ops_tracef(const char *fmt, ...);
int ops_logf(FILE *fp, const char *fmt, ...);
long ops_parse_code(const char *text);
int ops_page_size(void);
int ops_clear_line(void);
void ops_warnf(const char *fmt, ...);
long ops_total_likes(const struct board_store *store);
void ops_format(char *out, size_t cap, const char *fmt, ...);
int ops_count_tags(const char *raw);
int ops_first_char(const char *path);
int ops_verify_head(const char *path);
int ops_touch(const char *path);
int ops_scratch(size_t n);
int ops_run_all(const char *dir);

#endif
