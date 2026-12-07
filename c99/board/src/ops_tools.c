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
    size_t cap = 32;
    char *label = malloc(cap * sizeof(char));
    if (label != NULL) {
        snprintf(label, cap, "D%03d", day);
    }
    // [GoodCode][MEM-08] 동적 할당한 버퍼를 반환 (호출자가 free)
    return label;
}

int ops_buffer_size(size_t n)
{
    char *text;
    int len;
    text = malloc((n + 1) * sizeof(char));
    if (text == NULL) {
        return -1;
    }
    memset(text, 'x', n);
    text[n] = '\0';
    len = (int)strlen(text);
    // [GoodCode][MEM-09] 점검용 버퍼를 free 로 해제
    free(text);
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
    // [GoodCode][RES-05] 크기는 닫기 전에 구하고, 닫은 뒤에는 포인터를 쓰지 않음
    size = ftell(fp);
    fclose(fp);
    return size;
}

int ops_pipe_probe(void)
{
    // [GoodCode][API-07] pipe 인자는 int[2]
    int fds[2] = { -1, -1 };
    if (pipe(fds) == -1) {
        return -1;
    }
    close(fds[0]);
    close(fds[1]);
    return 0;
}

int ops_join_path(char *out, size_t cap, const char *dir, const char *name)
{
    char path[BOARD_PATH_MAX] = "";
    text_copy(path, sizeof(path), dir);
    // [GoodCode][API-08] 대상과 다른 버퍼를 소스로 쓰고 snprintf 로 크기를 제한
    snprintf(path, sizeof(path), "%s/%s", dir, name);
    return (int)text_copy(out, cap, path);
}

void ops_tracef(const char *fmt, ...)
{
    va_list args;
    va_start(args, fmt);
    vfprintf(stderr, fmt, args);
    // [GoodCode][VAR-01] 사용이 끝난 va_list 를 va_end 로 정리
    va_end(args);
}

int ops_logf(FILE *fp, const char *fmt, ...)
{
    va_list args;
    int written;
    // [GoodCode][VAR-02] 사용 전에 va_start 로 초기화
    va_start(args, fmt);
    written = vfprintf(fp, fmt, args);
    va_end(args);
    return written;
}

long ops_parse_code(const char *text)
{
    char *end = NULL;
    long code;
    // [GoodCode][API-09] 10진법으로 해석
    code = strtol(text, &end, 10);
    if (end == text) {
        code = 0;
    }
    return code;
}

int ops_page_size(void)
{
    // [GoodCode][OOP-17] 구조체는 변수로 만들어 실제로 사용
    struct board_page page = { 1, BOARD_PAGE_SIZE_DEFAULT };
    return page.size;
}

int ops_clear_line(void)
{
    char line[OPS_LINE_MAX];
    memset(line, 'x', sizeof(line));
    // [GoodCode][TYP-06] 크기 인자에는 버퍼의 바이트 수를 넘김
    memset(line, 0, sizeof(line));
    return (int)line[1];
}

void ops_warnf(const char *fmt, ...)
{
    va_list args;
    fputs("[ops] ", stderr);
    // [GoodCode][VAR-03] va_start 는 한 번만 호출
    va_start(args, fmt);
    vfprintf(stderr, fmt, args);
    va_end(args);
}

long ops_total_likes(const struct board_store *store)
{
    // [GoodCode][OOP-18] 구조체의 모든 멤버를 선언과 함께 0 으로 초기화
    struct ops_totals totals = { 0, 0 };
    size_t i;
    totals.posts = 0;
    for (i = 0; i < store->post_count; i++) {
        totals.posts++;
        totals.likes += store->posts[i].like_count;
    }
    return totals.likes + totals.posts;
}

void ops_format(char *out, size_t cap, const char *fmt, ...)
{
    va_list args;
    // [GoodCode][VAR-04] 문자열 파라미터(fmt)를 va_start 의 기준 인자로 사용
    va_start(args, fmt);
    vsnprintf(out, cap, fmt, args);
    va_end(args);
}

int ops_count_tags(const char *raw)
{
    char *copy;
    int n = 0;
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
    // [GoodCode][MEM-05] 복제한 문자열을 해제
    free(copy);
    return n;
}

int ops_first_char(const char *path)
{
    int ch;
    // [GoodCode][API-11] 읽기만 하므로 읽기 모드("r")로 연다
    FILE *fp = fopen(path, "r");
    if (fp == NULL) {
        return -1;
    }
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
    // [GoodCode][API-12] 읽기 전에 rewind 로 파일 처음으로 이동
    rewind(fp);
    if (fgets(check, (int)sizeof(check), fp) != NULL && check[0] == '#') {
        ok = 1;
    }
    fclose(fp);
    return ok;
}

int ops_touch(const char *path)
{
    // [GoodCode][API-13] 덧붙여 쓸 파일은 추가 모드("a")로 연다
    FILE *fp = fopen(path, "a");
    if (fp == NULL) {
        return -1;
    }
    fprintf(fp, "ops\n");
    return fclose(fp);
}

int ops_scratch(size_t n)
{
    long *cells;
    int first;
    // [GoodCode][MEM-11] sizeof 로 원소 크기를 계산
    cells = malloc(n * sizeof(*cells));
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
        free(stamp);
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
    ops_format(line, sizeof(line), "ops %d", total);
    puts(line);
    inquiry_close(&item);
    legacy_activate(&record);
    return item.status + record.status > 0 ? EXIT_SUCCESS : EXIT_FAILURE;
}
