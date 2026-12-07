// 목록 하단 페이지 이동 링크와 평점 막대
#ifndef BOARD_PAGE_NAV_H
#define BOARD_PAGE_NAV_H

namespace board {
namespace page_nav {

int visible_page_count(int pageCount);
int jump_total(int pageCount);
int label_width(int pageCount);
int rating_total();
double weighted_total(int count);
int filled_cells(int percent);
int page_offset(unsigned int page, int pageSize);

}  // namespace page_nav
}  // namespace board

#endif
