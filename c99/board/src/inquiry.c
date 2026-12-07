/* inquiry.c - 1:1 문의 접수, 답변 권한, 재전송 */
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#include "../include/board/inquiry.h"
#include "../include/board/inquiry_rule.h"
#include "../include/board/sysdecl.h"

size_t inquiry_count_urgent(const struct inquiry *items, size_t count)
{
    size_t urgent = 0;
    size_t i;
    int is_urgent = 0;
    for (i = 0; i < count; i++) {
        const struct inquiry *item = &items[i];
        // [GoodCode][STY-28] 비교식을 괄호로 묶어 대입하고, 조건은 변수로 검사
        is_urgent = (item->priority > 2);
        if (is_urgent) {
            urgent += (size_t)is_urgent;
        }
    }
    return urgent;
}

int inquiry_has_reply_right(int rights, int need)
{
    // [GoodCode][NUM-11] 0 이 아닌지로 검사
    if ((rights & need) != 0) {
        return 1;
    }
    return 0;
}

void inquiry_close(struct inquiry *item)
{
    // [GoodCode][STY-30] 대입 연산자로 상태를 설정
    item->status = INQUIRY_CLOSED;
}

int inquiry_can_answer(int grade, int is_staff, int is_owner, int closed, int spam, int locked)
{