/* legacy.h - 구 게시판(v1) 이관 도구: 등급/보존 정책 조회, 옛 코드 변환, 이관 전 점검 */
#ifndef BOARD_LEGACY_H
#define BOARD_LEGACY_H

#include <stddef.h>
#include "board.h"

#define LEGACY_CODE_MAX 24

struct legacy_record {
    long old_id;
    char code[LEGACY_CODE_MAX];
    double amount;
    int status;
    struct legacy_record *next;
};

/* 정책 값 조회 */
int legacy_grade_limit(void);
int legacy_page_limit(void);
int legacy_retention_days(void);
/* 옛 코드/플래그/보존일 변환 */
int legacy_format_code(int code);
int legacy_encode_flags(int flags);
int legacy_retention(int days);

int legacy_copy_code(char code[LEGACY_CODE_MAX], const char *src);
void legacy_activate(struct legacy_record *record);
int legacy_in_range(int low, int value, int high);
long legacy_recalc_scores(long *scores, size_t count);
int legacy_label(const struct legacy_record *record, char *out, size_t cap);
int legacy_has_next(const struct legacy_record *record);
int legacy_amount_matches(double expected, double paid);
long legacy_post_weight(const struct post *post);
int legacy_fee_steps(void);
int legacy_set_name(char *dest, size_t cap, const char *name);
int legacy_can_archive(int idle_days);
int legacy_sync(int attempts, int limit);

#endif
