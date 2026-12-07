// 목록 페이지 계산 (페이지 번호 창, 조회수 합계, 페이지 번호 파싱)
#ifndef BOARD_PAGINATION_H
#define BOARD_PAGINATION_H

#include <cstddef>
#include <string>
#include <vector>

#include "domain.h"

namespace board {
namespace paging {

// 화면 아래쪽 페이지 번호 창
struct PageWindow {
    int first;
    int last;
    int total;
};

// 페이지 이동 링크 (연결 리스트)
struct PageLink {
    long page;
    PageLink* next;
};

// 목록 조회 위치
class PageCursor {
public:
    PageCursor(int page, int size);
    explicit PageCursor(int page);

    int page() const { return page_; }
    int size() const { return size_; }

private:
    int page_ = 1;
    int size_ = 20;
};

int total_pages(int totalItems, int pageSize);
PageWindow make_window(int current, int total, int radius);
void jump_to_first(PageWindow& window);

bool is_valid_page(int minPage, int page, int maxPage);
bool is_later_page(int a, int b);
bool is_same_ratio(double a, double b);
bool is_last_page(PageLink* link);

// 답글이 달린 글 수
int count_visible_replies(const int* replyCounts, int n);

// 조회수 합계와 적립 점수
long sum_view_counts(const long* counts, int count);
int earned_points(const int* orders, int n);

// 페이지 번호 문자열 파싱. 잘못된 값이면 BoardError.
int parse_page_number(const std::string& text);
int page_or_first(const std::string& text);
int page_or_none(const std::string& text);

std::string list_page_links(const std::vector<std::string>& labels);
std::string page_owner_label(MemberRole role);
const char* page_mode(int flags);

// 페이지 번호 문자열 버퍼
char* make_page_buffer(std::size_t length);
void release_page_buffer(char* buffer);

}  // namespace paging
}  // namespace board

#endif
