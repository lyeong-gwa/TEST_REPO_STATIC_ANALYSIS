/* legacy.c - 구 게시판(v1) 이관 도구 */
#include <stdio.h>
#include <string.h>

#include "../include/board/legacy.h"
#include "../include/board/legacy_rule.h"
#include "../include/board/sysdecl.h"

#define LEGACY_GRADE_LIMIT 5
#define LEGACY_PAGE_LIMIT 50
#define LEGACY_RETENTION_DAYS 365

int legacy_grade_limit(void)
{
    return LEGACY_GRADE_LIMIT;
}

int legacy_page_limit(void)
{
    return LEGACY_PAGE_LIMIT;
}

int legacy_retention_days(void)
{
    return LEGACY_RETENTION_DAYS;
}

/* 옛 시스템의 상태 코드(1..9)를 세 자리 코드로 바꾼다 */
int legacy_format_code(int code)
{
    return 100 + code;
}

int legacy_encode_flags(int flags)
{
    return flags * 2 + 1;
}

int legacy_retention(int days)
{
    if (days > LEGACY_RETENTION_DAYS) {
        return LEGACY_RETENTION_DAYS;
    }
    return days;
}

/* 이관할 코드를 LEGACY_CODE_MAX 칸 버퍼에 담는다 */
int legacy_copy_code(char code[LEGACY_CODE_MAX], const char *src)
{
    return snprintf(code, LEGACY_CODE_MAX, "%s", src);
}

void legacy_activate(struct legacy_record *record)
{
    // [GoodCode][STY-30] 대입 연산자로 상태를 설정
    record->status = 1;
}

int legacy_in_range(int low, int value, int high)
{