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