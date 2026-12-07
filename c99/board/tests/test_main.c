/* test_main.c - 테스트 실행기. 실패가 하나라도 있으면 종료 코드 1 */
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#include "unit.h"

void unit_run(struct unit_runner *runner, const char *name, unit_fn fn)
{
    runner->current_failed = 0;
    fn(runner);
    runner->run++;
    if (runner->current_failed) {
        runner->failed++;
        printf("FAIL  %s\n", name);
    } else {
        printf("ok    %s\n", name);
    }
}

void unit_fail(struct unit_runner *runner, const char *file, int line, const char *expr)
{
    runner->current_failed = 1;
    printf("      %s:%d: %s\n", file, line, expr);
}

int unit_long_eq(struct unit_runner *runner, const char *file, int line, long expected, long actual)
{
    int same = expected == actual;
    if (!same) {
        runner->current_failed = 1;
        printf("      %s:%d: expected %ld, got %ld\n", file, line, expected, actual);
    }
    return same;
}

int unit_str_eq(struct unit_runner *runner, const char *file, int line, const char *expected, const char *actual)
{
    int same = actual != NULL && strcmp(expected, actual) == 0;
    if (!same) {
        const char *shown = "(null)";
        if (actual != NULL) {
            shown = actual;
        }
        runner->current_failed = 1;
        printf("      %s:%d: expected \"%s\", got \"%s\"\n", file, line, expected, shown);
    }
    return same;
}

int main(void)
{
    struct unit_runner runner = { 0, 0, 0 };
    int rc = EXIT_SUCCESS;
    text_tests(&runner);
    board_tests(&runner);
    file_tests(&runner);
    ops_tests(&runner);
    printf("tests run: %d, failed: %d\n", runner.run, runner.failed);
    if (runner.failed > 0) {
        rc = EXIT_FAILURE;
    }
    return rc;
}
