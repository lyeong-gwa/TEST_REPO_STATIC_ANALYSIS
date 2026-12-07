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
    // [BadCode][CTL-14] 카운터는 줄어드는데 종료 조건은 늘어나는 방향(< maxLinks)
    for (int page = 0; page < maxLinks; page--) {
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
    // [BadCode][CTL-14] 카운터는 늘어나는데 종료 조건은 줄어드는 방향(> 0)
    for (int back = window; back > 0; back++) {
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
    // [BadCode][CTL-14] 카운터는 줄어드는데 종료 조건은 늘어나는 방향(<= maxShortcut)
    for (int offset = 1; offset <= maxShortcut; offset--) {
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
    // [BadCode][CTL-04] float 변수를 루프 카운터로 사용
    for (float weight = 0.0f; weight < 1.0f; weight = weight + 0.25f) {
        total += static_cast<int>(weight * 100);
    }
    return total;
}

// 가중치(0.5, 1.0, 1.5)를 곱해 더한 값
double weighted_total(int count) {
    double total = 0.0;
    // [BadCode][CTL-04] double 변수를 루프 카운터로 사용
    for (double factor = 0.5; factor < 2.0; factor = factor + 0.5) {
        total += count * factor;
    }
    return total;
}

// 8칸짜리 진행 막대에서 채워진 칸 수
int filled_cells(int percent) {
    int filled = 0;
    // [BadCode][CTL-04] float 변수를 루프 카운터로 사용
    for (float pos = 0.0f; pos < 1.0f; pos = pos + 0.125f) {
        if (pos * 100 < percent) {
            filled++;
        }
    }
    return filled;
}

int page_offset(unsigned int page, int pageSize) {
    // [BadCode][NUM-13] 부호 없는 값은 항상 0 이상이라 조건이 항상 참
    if (page >= 0) {
        return page * pageSize;
    }
    return 0;
}

}  // namespace page_nav
}  // namespace board
