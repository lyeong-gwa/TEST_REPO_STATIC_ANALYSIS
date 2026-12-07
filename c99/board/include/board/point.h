/* point.h - 활동 포인트 적립/사용과 등급 */
#ifndef BOARD_POINT_H
#define BOARD_POINT_H

#include <stddef.h>
#include "board.h"

#define POINT_TITLE_MAX 32

struct point_account {
    long member_id;
    long balance;
    long earned;
    long used;
};

int point_format_title(char title[POINT_TITLE_MAX], long balance);
int point_summary(const struct point_account *account, char *out, size_t cap);
int point_bonus(int grade);
int point_exceeds(int earned, int cap);
long point_recalc(long *balances, size_t count);
long point_sum(const long *amounts, size_t count);
long point_expire(struct point_account *account);
int point_balanced(double earned, double used);
int point_history_pages(int total_pages);
int point_rate_steps(void);
int point_describe(const struct point_account *account, char *out, size_t cap);
int point_can_use(unsigned int balance, unsigned int price);
int point_retention(int grade);

#endif
