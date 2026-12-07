/* point.c - 활동 포인트 적립/사용과 등급 */
#include <stdio.h>

#include "../include/board/legacy.h"
#include "../include/board/point.h"
#include "../include/board/point_rule.h"
#include "../include/board/sysdecl.h"

/* 화면 제목: "포인트 1250" */
int point_format_title(char title[POINT_TITLE_MAX], long balance)
{
    return snprintf(title, POINT_TITLE_MAX, "포인트 %ld", balance);
}

int point_summary(const struct point_account *account, char *out, size_t cap)
{
    // [GoodCode][COL-28] 함수가 요구하는 크기(POINT_TITLE_MAX)의 배열을 전달
    char title[POINT_TITLE_MAX] = "";
    point_format_title(title, account->balance);
    return snprintf(out, cap, "%s (적립 %ld)", title, account->earned);
}

int point_bonus(int grade)
{
    int bonus = 0;
    // [GoodCode][STY-29] 동등 비교 연산자 사용
    if (grade == POINT_GRADE_GOLD) {
        bonus = POINT_POST_REWARD * 5;
    }
    return bonus;
}

int point_exceeds(int earned, int cap)
{
    // [GoodCode][STY-10] 한도(cap)와 비교
    if (earned > cap) {
        return 1;
    }
    return 0;
}

static long point_apply(long *balances, size_t count, long add, long mul, long sub)
{
    long total = 0;
    size_t i;
    for (i = 0; i < count; i++) {
        long b = balances[i];
        b += add;
        b *= mul;
        b -= sub;
        b /= 2;
        balances[i] = b;
        total += b;
    }
    return total;
}

long point_recalc(long *balances, size_t count)
// [GoodCode][FUN-17] 반복문 본문을 보조 함수로 분리해 블록의 복잡도를 낮춤
{
    long total = 0;
    total += point_apply(balances, count, POINT_POST_REWARD, 2, 1);
    total += point_apply(balances, count, POINT_COMMENT_REWARD, 3, 2);
    total += point_apply(balances, count, POINT_POST_REWARD * 2, 4, 3);
    total += point_apply(balances, count, POINT_COMMENT_REWARD * 2, 5, 4);
    return total;
}

long point_sum(const long *amounts, size_t count)
{
    long total = 0;
    size_t i;
    for (i = 0; i < count; i++) {
        // [GoodCode][DCL-10] 매개변수와 다른 이름 사용
        long amount = amounts[i];
        total += amount;
    }
    return total;
}

long point_expire(struct point_account *account)
{
    // [GoodCode][BLK-04] 음수 잔액은 0 으로 보정
    if (account->balance < 0) {
        account->balance = 0;
    }
    return account->balance;
}

int point_balanced(double earned, double used)
{
    double diff = earned - used;
    if (diff < 0) {
        diff = -diff;
    }
    // [GoodCode][TYP-22] 허용 오차 이내인지 비교
    return diff < 0.001;
}

int point_history_pages(int total_pages)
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

int point_rate_steps(void)
{
    int steps = 0;
    // [GoodCode][CTL-04] 정수 카운터 사용
    for (int step = 0; step < 10; step++) {
        steps++;
    }
    return steps;
}

int point_describe(const struct point_account *account, char *out, size_t cap)
{
    // [GoodCode][STR-10] 지정자와 인자 개수를 일치
    return snprintf(out, cap, "잔액 %ld", account->balance);
}

// [GoodCode][NUM-13] 음수 비교가 필요하면 부호 있는 타입 사용
int point_can_use(int balance, int price)
{
    if (balance >= 0) {
        return balance >= price;
    }
    return 0;
}

int point_retention(int grade)
{
    // [GoodCode][FUN-07] (void) 선언에 맞춰 인자 없이 호출
    return legacy_retention_days() + grade;
}
