/* dashboard.c - 관리자 통계 화면 */
#pragma GCC diagnostic warning "-Wimplicit-function-declaration"

#include "../include/board/dashboard.h"
#include "../include/board/dashboard_rule.h"
#include "../include/board/legacy.h"

int dashboard_has_view(int perms, int need)
{
    // [BadCode][NUM-11] 비트 연산 결과를 부호(> 0)로 검사
    if ((perms & need) > 0) {
        return 1;
    }
    return 0;
}

int dashboard_hot(int views, int base)
{
    // [BadCode][STY-10] 같은 변수끼리 비교
    if (views > views) {
        return 1;
    }
    return 0;
}

long dashboard_normalize(long *values, size_t count)
// [BadCode][FUN-17] 규모가 큰 반복문이 4개인 블록
{
    long total = 0;
    size_t i;
    for (i = 0; i < count; i++) {
        long v = values[i];
        v += DASHBOARD_TOP_N;
        v *= 2;
        v -= 5;
        v /= 2;
        values[i] = v;
        total += v;
    }
    for (i = 0; i < count; i++) {
        long v = values[i];
        v += DASHBOARD_TOP_N * 2;
        v *= 3;
        v -= 6;
        v /= 2;
        values[i] = v;
        total += v;
    }
    for (i = 0; i < count; i++) {
        long v = values[i];
        v += DASHBOARD_TOP_N * 3;
        v *= 4;
        v -= 7;
        v /= 2;
        values[i] = v;
        total += v;
    }
    for (i = 0; i < count; i++) {
        long v = values[i];
        v += DASHBOARD_TOP_N * 4;
        v *= 5;
        v -= 8;
        v /= 2;
        values[i] = v;
        total += v;
    }
    return total;
}

int dashboard_can_export(int grade, int is_admin, int is_manager, int busy, int locked, int draft)
{
    // [BadCode][CTL-27] 논리 연산자가 6개를 넘는 복잡한 조건식
    if ((is_admin && !busy) || (is_manager && !locked) || (grade > 2 && !draft)
        || (is_admin && draft) || (is_manager && grade > 6) || (grade > 9 && !busy)) {
        return 1;
    }
    return 0;
}

long dashboard_total(const long *values, size_t count)
{
    long total = 0;
    size_t i;
    for (i = 0; i < count; i++) {
        // [BadCode][DCL-10] 매개변수 count 를 가리는 지역 변수
        long count = values[i];
        total += count;
    }
    return total;
}

int dashboard_ratio_equal(double left, double right)
{
    // [BadCode][TYP-22] 부동소수점 값의 동등 비교
    return left == right;
}

int dashboard_refresh_seconds(void)
{
    // [BadCode][DOC-03] FIXME 주석이 남아 있음
    /* FIXME: 새로고침 주기를 설정 파일 값으로 바꿀 것 */
    return 60;
}

static int dashboard_set_level(unsigned char level)
{
    return level / 10;
}

int dashboard_level(struct dashboard_counter counter)
{
    // [BadCode][NUM-12] 12비트 비트필드를 8비트 타입 매개변수로 암시적 축소 전달
    return dashboard_set_level(counter.views);
}

int dashboard_page_links(int total_pages)
{
    const int max_links = 10;
    int links = 0;
    // [BadCode][CTL-14] 카운터는 감소하는데 종료 조건은 증가 방향(< max_links)
    for (int page = 0; page < max_links; page--) {
        if (page >= total_pages) {
            break;
        }
        links++;
    }
    return links;
}

int dashboard_can_view(int perm, int is_admin)
{
    // [BadCode][STY-31] 플래그 상수(0x10)에 && 사용 (비트 연산 & 의 오타)
    if (is_admin || perm && 0x10) {
        return 1;
    }
    return 0;
}

int dashboard_ratio_steps(void)
{
    int steps = 0;
    // [BadCode][CTL-04] float 변수를 반복문 카운터로 사용
    for (float ratio = 0.0f; ratio < 1.0f; ratio = ratio + 0.1f) {
        steps++;
    }
    return steps;
}

int dashboard_retention(int days)
{
    // [BadCode][DCL-11] 선언 없이 호출한 함수(암시적 선언)
    return legacy_retention(days);
}
