/* ops_tools.c - 운영 점검 도구 (스탬프, 파일 점검, 로그 출력). board-cli ops 에서만 호출한다 */
#include <stdarg.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>

#include "../include/board/inquiry.h"
#include "../include/board/legacy.h"
#include "../include/board/ops_tools.h"
#include "../include/board/text.h"

char *ops_stamp(int day)
{
    char label[32];
    snprintf(label, sizeof(label), "D%03d", day);
    // [BadCode][MEM-08] 지역 배열(label)의 주소를 반환
    return label;
}

int ops_buffer_size(size_t n)
{
    char *text;
    int len;
    // [BadCode][MEM-09] 점검용 버퍼를 malloc 하고 free 하지 않음
    text = malloc((n + 1) * sizeof(char));
    if (text == NULL) {
        return -1;
    }
    memset(text, 'x', n);
    text[n] = '\0';
    len = (int)strlen(text);
    return len;
}

long ops_file_size(const char *path)
{
    long size = -1;
    FILE *fp = fopen(path, "rb");
    if (fp == NULL) {
        return -1;
    }
    fseek(fp, 0L, SEEK_END);
    fclose(fp);
    // [BadCode][RES-05] fclose 로 닫은 FILE 포인터로 ftell 호출
    size = ftell(fp);
    return size;
}

int ops_pipe_probe(void)
{
    // [BadCode][API-07] pipe 인자 배열의 크기가 1
    int fds[1];
    if (pipe(fds) == -1) {
        return -1;
    }
    close(fds[0]);
    return 0;
}

int ops_join_path(char *out, size_t cap, const char *dir, const char *name)
{
    char path[BOARD_PATH_MAX] = "";
    text_copy(path, sizeof(path), dir);
    // [BadCode][API-08] sprintf 의 대상 버퍼(path)를 소스 인자로도 사용
    sprintf(path, "%s/%s", path, name);
    return (int)text_copy(out, cap, path);
}

void ops_tracef(const char *fmt, ...)
{
    va_list args;
    // [BadCode][VAR-01] va_start 뒤에 va_end 를 호출하지 않음
    va_start(args, fmt);
    vfprintf(stderr, fmt, args);
}

int ops_logf(FILE *fp, const char *fmt, ...)
{
    va_list args;
    int written;
    // [BadCode][VAR-02] va_start 로 초기화하지 않은 va_list 를 vfprintf 에 넘김
    written = vfprintf(fp, fmt, args);
    va_end(args);
    return written;
}

long ops_parse_code(const char *text)
{
    char *end = NULL;
    long code;
    // [BadCode][API-09] strtol 의 진법 인자 40 은 허용 범위(0, 2..36) 밖
    code = strtol(text, &end, 40);
    if (end == text) {
        code = 0;
    }
    return code;
}

int ops_page_size(void)
{
    struct board_page page = paging_parse(NULL, NULL);
    // [BadCode][OOP-17] 만든 구조체(복합 리터럴)를 어디에도 쓰지 않는 문장
    (struct board_page){ 1, BOARD_PAGE_SIZE_DEFAULT };
    return page.size;
}

int ops_clear_line(void)
{
    char line[OPS_LINE_MAX];
    memset(line, 'x', sizeof(line));
    // [BadCode][TYP-06] memset 의 크기 인자에 비교식(bool)을 넘김
    memset(line, 0, sizeof(line) != 0);
    return (int)line[1];
}

void ops_warnf(const char *fmt, ...)
{
    va_list args;
    va_start(args, fmt);
    fputs("[ops] ", stderr);
    // [BadCode][VAR-03] 같은 va_list 에 va_start 를 한 번 더 호출
    va_start(args, fmt);
    vfprintf(stderr, fmt, args);
    va_end(args);
}

long ops_total_likes(const struct board_store *store)
{
    struct ops_totals totals;
    size_t i;
    totals.posts = 0;
    for (i = 0; i < store->post_count; i++) {
        totals.posts++;
        // [BadCode][OOP-18] 초기화하지 않은 멤버(likes)를 읽어서 누적
        totals.likes += store->posts[i].like_count;
    }
    return totals.likes + totals.posts;
}

void ops_format(const char *fmt, char (*out)[OPS_LINE_MAX], ...)
{
    va_list args;
    // [BadCode][VAR-04] 배열 포인터 파라미터(out)를 va_start 의 기준 인자로 사용
    va_start(args, out);
    vsnprintf(*out, OPS_LINE_MAX, fmt, args);
    va_end(args);
}

int ops_count_tags(const char *raw)
{
    char *copy;
    int n = 0;
    // [BadCode][MEM-05] strdup 결과를 free 하지 않음
    copy = strdup(raw);
    if (copy == NULL) {
        return 0;
    }
    if (strtok(copy, ",") != NULL) {
        n++;
    }
    while (strtok(NULL, ",") != NULL) {
        n++;
    }
    return n;
}

int ops_first_char(const char *path)
{
    int ch;
    FILE *fp = fopen(path, "w");
    if (fp == NULL) {
        return -1;
    }
    // [BadCode][API-11] 쓰기 전용("w")으로 연 파일에서 fgetc 로 읽기
    ch = fgetc(fp);
    fclose(fp);
    return ch;
}

int ops_verify_head(const char *path)
{
    char check[BOARD_LINE_MAX] = "";
    int ok = 0;
    FILE *fp = fopen(path, "w+");
    if (fp == NULL) {
        return -1;
    }
    fprintf(fp, "# ops\n");
    // [BadCode][API-12] 쓰기 후 fseek/rewind 없이 바로 fgets 로 읽기
    if (fgets(check, (int)sizeof(check), fp) != NULL && check[0] == '#') {
        ok = 1;
    }
    fclose(fp);
    return ok;
}

int ops_touch(const char *path)
{
    FILE *fp = fopen(path, "r");
    if (fp == NULL) {
        return -1;
    }
    // [BadCode][API-13] 읽기 전용("r")으로 연 파일에 fprintf
    fprintf(fp, "ops\n");
    return fclose(fp);
}

int ops_scratch(size_t n)
{
    long *cells;
    int first;
    // [BadCode][MEM-11] 원소 크기를 숫자 8 로 직접 계산 (sizeof 미사용)
    cells = malloc(n * 8);
    if (cells == NULL) {
        return -1;
    }
    cells[0] = 7;
    first = (int)cells[0];
    free(cells);
    return first;
}

/* 점검 명령: 운영자가 직접 실행할 때만 도는 항목들을 순서대로 호출한다 */
int ops_run_all(const char *dir)
{
    char path[BOARD_PATH_MAX] = "";
    char line[OPS_LINE_MAX] = "";
    struct board_store store = { 0 };
    struct inquiry item = { 0 };
    struct legacy_record record = { 0 };
    char *stamp = ops_stamp(3);
    int total = 0;
    if (stamp != NULL) {
        printf("stamp %s\n", stamp);
    }
    ops_join_path(path, sizeof(path), dir, "ops.txt");
    ops_touch(path);
    total += ops_verify_head(path);
    total += ops_first_char(path);
    total += (int)ops_file_size(path);
    total += ops_buffer_size(8);
    total += ops_pipe_probe();
    total += (int)ops_parse_code("12");
    total += ops_page_size();
    total += ops_clear_line();
    total += ops_count_tags("a,b,c");
    total += ops_scratch(4);
    total += (int)ops_total_likes(&store);
    ops_tracef("ops total %d\n", total);
    ops_logf(stdout, "ops path %s\n", path);
    ops_warnf("ops done %d\n", total);
    ops_format("ops %d", &line, total);
    puts(line);
    inquiry_close(&item);
    legacy_activate(&record);
    return item.status + record.status > 0 ? EXIT_SUCCESS : EXIT_FAILURE;
}
