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
    // [GoodCode][STY-20] 논리 연산자로 두 범위 조건을 결합
    if (low < value && value < high) {
        return 1;
    }
    return 0;
}

static long legacy_adjust(long *scores, size_t count, long add, long mul, long sub)
{
    long sum = 0;
    size_t i;
    for (i = 0; i < count; i++) {
        long v = scores[i];
        v += add;
        v *= mul;
        v -= sub;
        v /= 2;
        scores[i] = v;
        sum += v;
    }
    return sum;
}

long legacy_recalc_scores(long *scores, size_t count)
// [GoodCode][FUN-17] 반복문 본문을 보조 함수로 분리해 블록의 복잡도를 낮춤
{
    long sum = 0;
    sum += legacy_adjust(scores, count, 3, 2, 7);
    sum += legacy_adjust(scores, count, 5, 3, 9);
    sum += legacy_adjust(scores, count, 7, 4, 11);
    sum += legacy_adjust(scores, count, 9, 5, 13);
    return sum;
}

int legacy_label(const struct legacy_record *record, char *out, size_t cap)
{
    int written = 0;
    // [GoodCode][COL-28] 함수가 요구하는 크기(LEGACY_CODE_MAX)의 배열을 전달
    char code[LEGACY_CODE_MAX] = "";
    do {
        if (record == NULL || cap == 0) {
            // [GoodCode][CTL-09] 한 번만 도는 블록이므로 break 로 빠져나감
            break;
        }
        legacy_copy_code(code, record->code);
        written = snprintf(out, cap, "L-%s", code);
    } while (0);
    return written;
}

int legacy_has_next(const struct legacy_record *record)
{
    // [GoodCode][NUL-05] 필드의 값을 NULL 과 비교
    if (record->next == NULL) {
        return 0;
    }
    return 1;
}

int legacy_amount_matches(double expected, double paid)
{
    double diff = expected - paid;
    if (diff < 0) {
        diff = -diff;
    }
    // [GoodCode][TYP-22] 허용 오차 이내인지 비교
    return diff < 0.001;
}

// [GoodCode][FUN-18] const 포인터로 전달
long legacy_post_weight(const struct post *post)
{
    return (long)post->view_count + post->like_count * 3L;
}

int legacy_fee_steps(void)
{
    int steps = 0;
    // [GoodCode][CTL-04] 정수 카운터 사용
    for (int step = 0; step < 10; step++) {
        steps++;
    }
    return steps;
}

int legacy_set_name(char *dest, size_t cap, const char *name)
{
    if (strlen(name) >= cap) {
        return -1;
    }
    // [GoodCode][STR-26] 길이는 위에서 검사했으므로 반환값을 쓰지 않고 복사
    strcpy(dest, name);
    return 0;
}

// [GoodCode][NUM-13] 음수 비교가 필요하면 부호 있는 타입 사용
int legacy_can_archive(int idle_days)
{
    if (idle_days >= 0) {
        return idle_days >= LEGACY_RETENTION_DAYS;
    }
    return 0;
}

// [GoodCode][CTL-28] goto 대신 반복문과 조기 반환 사용
int legacy_sync(int attempts, int limit)
{
    int tries = 0;
    int done = 0;
    do {
        tries++;
    } while (tries < attempts);
    do {
        done++;
    } while (done < attempts);
    if (tries > limit) {
        return 1;
    }
    if (done > limit) {
        return 2;
    }
    return 0;
}
