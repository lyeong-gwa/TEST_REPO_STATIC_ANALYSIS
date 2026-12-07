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
    char title[16] = "";
    // [BadCode][COL-28] 크기 16 배열을 크기 32 를 요구하는 함수에 전달
    point_format_title(title, account->balance);
    return snprintf(out, cap, "%s (적립 %ld)", title, account->earned);
}

int point_bonus(int grade)
{
    int bonus = 0;
    // [BadCode][STY-29] 비교(==) 대신 대입(=) 사용
    if (grade = POINT_GRADE_GOLD) {
        bonus = POINT_POST_REWARD * 5;
    }
    return bonus;
}

int point_exceeds(int earned, int cap)
{
    // [BadCode][STY-10] 같은 변수끼리 비교
    if (earned > earned) {
        return 1;
    }
    return 0;
}

long point_recalc(long *balances, size_t count)
// [BadCode][FUN-17] 규모가 큰 반복문이 4개인 블록
{
    long total = 0;
    size_t i;
    for (i = 0; i < count; i++) {
        long b = balances[i];
        b += POINT_POST_REWARD;
        b *= 2;
        b -= 1;
        b /= 2;
        balances[i] = b;
        total += b;
    }
    for (i = 0; i < count; i++) {
        long b = balances[i];
        b += POINT_COMMENT_REWARD;
        b *= 3;
        b -= 2;
        b /= 2;
        balances[i] = b;
        total += b;
    }
    for (i = 0; i < count; i++) {
        long b = balances[i];
        b += POINT_POST_REWARD * 2;
        b *= 4;
        b -= 3;
        b /= 2;
        balances[i] = b;
        total += b;
    }
    for (i = 0; i < count; i++) {
        long b = balances[i];
        b += POINT_COMMENT_REWARD * 2;
        b *= 5;
        b -= 4;
        b /= 2;
        balances[i] = b;
        total += b;
    }
    return total;
}

long point_sum(const long *amounts, size_t count)
{
    long total = 0;
    size_t i;
    for (i = 0; i < count; i++) {
        // [BadCode][DCL-10] 매개변수 count 를 가리는 지역 변수
        long count = amounts[i];
        total += count;
    }
    return total;
}

long point_expire(struct point_account *account)
{
    // [BadCode][BLK-04] 조건이 참이어도 수행하는 동작이 없는 if
    if (account->balance < 0) {
    }
    return account->balance;
}

int point_balanced(double earned, double used)
{
    // [BadCode][TYP-22] 부동소수점 값의 동등 비교
    return earned == used;
}

int point_history_pages(int total_pages)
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

int point_rate_steps(void)
{
    int steps = 0;
    // [BadCode][CTL-04] float 변수를 반복문 카운터로 사용
    for (float rate = 0.0f; rate < 1.0f; rate = rate + 0.1f) {
        steps++;
    }
    return steps;
}

int point_describe(const struct point_account *account, char *out, size_t cap)
{
    // [BadCode][STR-10] 형식 지정자는 1개인데 인자는 2개
    return snprintf(out, cap, "잔액 %ld", account->balance, account->earned);
}

int point_can_use(unsigned int balance, unsigned int price)
{
    // [BadCode][NUM-13] 부호 없는 값은 항상 0 이상이므로 조건이 항상 참
    if (balance >= 0) {
        return balance >= price;
    }
    return 0;
}

int point_retention(int grade)
{
    // [BadCode][FUN-07] 매개변수가 없는 선언의 함수에 인자를 전달
    return legacy_retention_days(grade) + grade;
}
