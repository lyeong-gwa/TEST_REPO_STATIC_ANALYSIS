/* unit.h - 외부 의존성 없는 작은 테스트 도구 */
#ifndef BOARD_UNIT_H
#define BOARD_UNIT_H

struct unit_runner {
    int run;
    int failed;
    int current_failed;
};

typedef void (*unit_fn)(struct unit_runner *runner);

void unit_run(struct unit_runner *runner, const char *name, unit_fn fn);
void unit_fail(struct unit_runner *runner, const char *file, int line, const char *expr);
int unit_long_eq(struct unit_runner *runner, const char *file, int line, long expected, long actual);
int unit_str_eq(struct unit_runner *runner, const char *file, int line, const char *expected, const char *actual);

#define UNIT_TRUE(runner, cond)                                  \
    do {                                                         \
        if (!(cond)) {                                           \
            unit_fail((runner), __FILE__, __LINE__, #cond);      \
            return;                                              \
        }                                                        \
    } while (0)

#define UNIT_EQ_LONG(runner, expected, actual)                                             \
    do {                                                                                   \
        if (!unit_long_eq((runner), __FILE__, __LINE__, (long)(expected), (long)(actual))) { \
            return;                                                                        \
        }                                                                                  \
    } while (0)

#define UNIT_EQ_STR(runner, expected, actual)                                      \
    do {                                                                           \
        if (!unit_str_eq((runner), __FILE__, __LINE__, (expected), (actual))) {    \
            return;                                                                \
        }                                                                          \
    } while (0)

void text_tests(struct unit_runner *runner);
void board_tests(struct unit_runner *runner);
void file_tests(struct unit_runner *runner);
void ops_tests(struct unit_runner *runner);

#endif
