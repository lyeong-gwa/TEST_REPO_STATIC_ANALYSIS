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
    // [BadCode][STY-30] 비교(==) 결과를 버리는 문장 (대입 의도)
    record->status == 1;
}

int legacy_in_range(int low, int value, int high)
{
    // [BadCode][STY-20] 비교식의 결과(0/1)를 다시 비교
    if (low < value < high) {
        return 1;
    }
    return 0;
}

long legacy_recalc_scores(long *scores, size_t count)
// [BadCode][FUN-17] 규모가 큰 반복문이 4개인 블록
{
    long sum = 0;
    size_t i;
    for (i = 0; i < count; i++) {
        long v = scores[i];
        v += 3;
        v *= 2;
        v -= 7;
        v /= 2;
        scores[i] = v;
        sum += v;
    }
    for (i = 0; i < count; i++) {
        long v = scores[i];
        v += 5;
        v *= 3;
        v -= 9;
        v /= 2;
        scores[i] = v;
        sum += v;
    }
    for (i = 0; i < count; i++) {
        long v = scores[i];
        v += 7;
        v *= 4;
        v -= 11;
        v /= 2;
        scores[i] = v;
        sum += v;
    }
    for (i = 0; i < count; i++) {
        long v = scores[i];
        v += 9;
        v *= 5;
        v -= 13;
        v /= 2;
        scores[i] = v;
        sum += v;
    }
    return sum;
}

int legacy_label(const struct legacy_record *record, char *out, size_t cap)
{
    int written = 0;
    char code[16] = "";
    do {
        if (record == NULL || cap == 0) {
            // [BadCode][CTL-09] 조건이 항상 거짓인 do-while 안의 continue
            continue;
        }
        // [BadCode][COL-28] 크기 16 배열을 크기 24 를 요구하는 함수에 전달
        legacy_copy_code(code, record->code);
        written = snprintf(out, cap, "L-%s", code);
    } while (0);
    return written;
}

int legacy_has_next(const struct legacy_record *record)
{
    // [BadCode][NUL-05] 필드의 주소는 NULL 이 될 수 없음
    if (&record->next == 0) {
        return 0;
    }
    return 1;
}

int legacy_amount_matches(double expected, double paid)
{
    // [BadCode][TYP-22] 부동소수점 값의 동등 비교
    return expected == paid;
}

// [BadCode][FUN-18] 큰 구조체(struct post)를 값으로 전달
long legacy_post_weight(struct post post)
{
    return (long)post.view_count + post.like_count * 3L;
}

int legacy_fee_steps(void)
{
    int steps = 0;
    // [BadCode][CTL-04] float 변수를 반복문 카운터로 사용
    for (float rate = 0.0f; rate < 1.0f; rate = rate + 0.1f) {
        steps++;
    }
    return steps;
}

int legacy_set_name(char *dest, size_t cap, const char *name)
{
    if (strlen(name) >= cap) {
        return -1;
    }
    // [BadCode][STR-26] strcpy 의 반환값(dest)을 성공 여부로 사용
    if (!strcpy(dest, name)) {
        return -1;
    }
    return 0;
}

int legacy_can_archive(unsigned int idle_days)
{
    // [BadCode][NUM-13] 부호 없는 값은 항상 0 이상
    if (idle_days >= 0) {
        return idle_days >= LEGACY_RETENTION_DAYS;
    }
    return 0;
}

// [BadCode][CTL-28] 앞/뒤로 이동하는 goto 가 여러 개
int legacy_sync(int attempts, int limit)
{
    int tries = 0;
    int done = 0;
retry_load:
    tries++;
    if (tries < attempts) {
        goto retry_load;
    }
retry_save:
    done++;
    if (done < attempts) {
        goto retry_save;
    }
    if (tries > limit) {
        goto fail_load;
    }
    if (done > limit) {
        goto fail_save;
    }
    return 0;
fail_load:
    return 1;
fail_save:
    return 2;
}
