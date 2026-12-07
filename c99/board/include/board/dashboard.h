/* dashboard.h - 관리자 통계 화면 */
#ifndef BOARD_DASHBOARD_H
#define BOARD_DASHBOARD_H

#include <stddef.h>
#include "board.h"

struct dashboard_counter {
    unsigned int views : 12;
    unsigned int posts : 12;
};

int dashboard_has_view(int perms, int need);
int dashboard_hot(int views, int base);
long dashboard_normalize(long *values, size_t count);
int dashboard_can_export(int grade, int is_admin, int is_manager, int busy, int locked, int draft);
long dashboard_total(const long *values, size_t count);
int dashboard_ratio_equal(double left, double right);
int dashboard_refresh_seconds(void);
int dashboard_level(struct dashboard_counter counter);
int dashboard_page_links(int total_pages);
int dashboard_can_view(int perm, int is_admin);
int dashboard_ratio_steps(void);
int dashboard_retention(int days);

#endif
