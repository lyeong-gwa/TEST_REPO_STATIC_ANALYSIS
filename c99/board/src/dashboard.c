/* dashboard.c - 관리자 통계 화면 */

#include "../include/board/dashboard.h"
#include "../include/board/dashboard_rule.h"
#include "../include/board/legacy.h"

int dashboard_has_view(int perms, int need)
{
    // [GoodCode][NUM-11] 0 이 아닌지로 검사
    if ((perms & need) != 0) {
        return 1;
    }
    return 0;
}

int dashboard_hot(int views, int base)
{
    // [GoodCode][STY-10] 기준 조회수(base)와 비교
    if (views > base) {
        return 1;
    }
    return 0;
}

static long dashboard_scale(long *values, size_t count, long add, long mul, long sub)
{
    long total = 0;
    size_t i;
    for (i = 0; i < count; i++) {
        long v = values[i];
        v += add;
        v *= mul;
        v -= sub;
        v /= 2;
        values[i] = v;
        total += v;
    }
    return total;
}

long dashboard_normalize(long *values, size_t count)
// [GoodCode][FUN-17] 반복문 본문을 보조 함수로 분리해 블록의 복잡도를 낮춤
{
    long total = 0;
    total += dashboard_scale(values, count, DASHBOARD_TOP_N, 2, 5);
    total += dashboard_scale(values, count, DASHBOARD_TOP_N * 2, 3, 6);
    total += dashboard_scale(values, count, DASHBOARD_TOP_N * 3, 4, 7);
    total += dashboard_scale(values, count, DASHBOARD_TOP_N * 4, 5, 8);
    return total;
}

int dashboard_can_export(int grade, int is_admin, int is_manager, int busy, int locked, int draft)
{
    // [GoodCode][CTL-27] 조건을 의미 단위(관리자/매니저/등급)로 나누어 이름을 붙임
    int admin = (is_admin && !busy) || (is_admin && draft);
    int manager = (is_manager && !locked) || (is_manager && grade > 6);
    int senior = (grade > 2 && !draft) || (grade > 9 && !busy);
    if (admin || manager || senior) {
        return 1;
    }
    return 0;
}

long dashboard_total(const long *values, size_t count)
{
    long total = 0;
    size_t i;
    for (i = 0; i < count; i++) {
        // [GoodCode][DCL-10] 매개변수와 다른 이름 사용
        long value = values[i];
        total += value;
    }
    return total;
}

int dashboard_ratio_equal(double left, double right)
{
    double diff = left - right;
    if (diff < 0) {
        diff = -diff;
    }
    // [GoodCode][TYP-22] 허용 오차 이내인지 비교
    return diff < 0.001;
}

int dashboard_refresh_seconds(void)
{
    // [GoodCode][DOC-03] 고정 주기(60초)로 확정하고 FIXME 를 제거
    /* 새로고침 주기는 60초로 고정 */
    return 60;
}

static int dashboard_set_level(unsigned char level)
{
    return level / 10;
}

int dashboard_level(struct dashboard_counter counter)
{
    // [GoodCode][NUM-12] 명시적 형변환으로 의도를 표현
    return dashboard_set_level((unsigned char)(counter.views & 0xFFu));
}

int dashboard_page_links(int total_pages)
{
    const int max_links = 10;
    int links = 0;
    // [GoodCode][CTL-14] 카운터 증가 방향과 종료 조건을 일치
    for (int page = 0; page < max_links; page++) {
        if (page >= total_pages) {
            break;
        }
        links++;
    }
    return links;
}

int dashboard_can_view(int perm, int is_admin)
{
    // [GoodCode][STY-31] 비트 연산자 & 로 조회 권한 비트 검사
    if (is_admin || (perm & 0x10)) {
        return 1;
    }
    return 0;
}

int dashboard_ratio_steps(void)
{
    int steps = 0;
    // [GoodCode][CTL-04] 정수 카운터 사용
    for (int step = 0; step < 10; step++) {
        steps++;
    }
    return steps;
}

int dashboard_retention(int days)
{
    // [GoodCode][DCL-11] legacy.h 에 원형을 선언해 두고 호출
    return legacy_retention(days);
}
