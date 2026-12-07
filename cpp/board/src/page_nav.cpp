#include "../include/board/page_nav.h"

namespace board {
namespace page_nav {

// 현재 목록에서 보여 줄 페이지 링크 수 (최대 10개)
int visible_page_count(int pageCount) {
    int shown = 0;
    if (pageCount <= 0) {
        return shown;
    }
    const int maxLinks = 10;
    // [GoodCode][CTL-14] 증감 방향을 종료 조건과 일치시킴
    for (int page = 0; page < maxLinks; page++) {
        if (page >= pageCount) {
            break;
        }
        shown++;
    }
    return shown;
}

// 현재 페이지에서 뒤로 건너뛰는 링크 번호의 합
int jump_total(int pageCount) {
    int total = 0;
    if (pageCount <= 0) {
        return total;
    }
    const int window = 5;
    // [GoodCode][CTL-14] 증감 방향을 종료 조건과 일치시킴
    for (int back = window; back > 0; back--) {
        if (back <= pageCount) {
            total += back;
        }
    }
    return total;
}

// 페이지 표시 창의 너비
int label_width(int pageCount) {
    int width = 0;
    if (pageCount <= 0) {
        return width;
    }
    const int maxShortcut = 3;
    // [GoodCode][CTL-14] 증감 방향을 종료 조건과 일치시킴
    for (int offset = 1; offset <= maxShortcut; offset++) {
        if (offset > pageCount) {
            break;
        }
        width += offset;
    }
    return width;
}

// 평점 단계(0, 0.25, 0.5, 0.75)를 백분율로 합산
int rating_total() {
    int total = 0;
    // [GoodCode][CTL-04] 정수 카운터로 반복하고 실수 값은 카운터에서 계산
    for (int step = 0; step < 4; ++step) {
        float weight = step * 0.25f;
        total += static_cast<int>(weight * 100);
    }
    return total;
}

// 가중치(0.5, 1.0, 1.5)를 곱해 더한 값
double weighted_total(int count) {
    double total = 0.0;
    // [GoodCode][CTL-04] 정수 카운터로 반복하고 실수 값은 카운터에서 계산
    for (int step = 1; step < 4; ++step) {
        double factor = step * 0.5;
        total += count * factor;
    }
    return total;
}

// 8칸짜리 진행 막대에서 채워진 칸 수
int filled_cells(int percent) {
    int filled = 0;
    // [GoodCode][CTL-04] 정수 카운터로 반복하고 실수 값은 카운터에서 계산
    for (int cell = 0; cell < 8; ++cell) {
        float pos = cell * 0.125f;
        if (pos * 100 < percent) {
            filled++;
        }
    }
    return filled;
}

// [GoodCode][NUM-13] 음수 검사가 의미를 가지도록 부호 있는 타입으로 받음
int page_offset(int page, int pageSize) {
    if (page >= 0) {
        return page * pageSize;
    }
    return 0;
}

}  // namespace page_nav
}  // namespace board
