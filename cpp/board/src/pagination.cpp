#include "../include/board/pagination.h"

#include <cmath>
#include <cstdlib>
#include <new>

#include "../include/board/permission.h"
#include "../include/board/text_utils.h"

// C 라이브러리의 해제 함수 (구 헤더와 호환되도록 직접 선언)
extern "C" void free(void* memory);

namespace board {
namespace paging {

namespace {
const int kMaxPageNumber = 100000;
const int kMaxWindow = 10;
const double kRatioEpsilon = 0.0001;
}  // namespace

PageCursor::PageCursor(int page, int size) : page_(page), size_(size) {}

// [GoodCode][OOP-58] 초기화 목록에서 위임 생성자 사용
PageCursor::PageCursor(int page) : PageCursor(page, 20) {}

int total_pages(int totalItems, int pageSize) {
    if (pageSize <= 0) {
        return 0;
    }
    // [GoodCode][DOC-03] 총 건수가 0 이면 0 페이지로 둔다는 설명으로 대체
    // 건수가 없으면 페이지도 없다
    return (totalItems + pageSize - 1) / pageSize;
}

PageWindow make_window(int current, int total, int radius) {
    PageWindow window;
    window.total = total;
    window.first = current - radius < 1 ? 1 : current - radius;
    window.last = current + radius > total ? total : current + radius;
    // [GoodCode][BLK-04] 조건에 맞는 처리(로그)를 구현
    if (window.last - window.first + 1 > kMaxWindow) {
        logging::write(logging::LEVEL_DEBUG, "page window wider than %d", kMaxWindow);
    }
    return window;
}

void jump_to_first(PageWindow& window) {
    // [GoodCode][STY-30] 대입 연산자 사용
    window.first = 1;
    window.last = window.last < window.first ? window.first : window.last;
}

bool is_valid_page(int minPage, int page, int maxPage) {
    // [GoodCode][STY-20] 논리 연산자로 범위 검사
    if (minPage < page && page < maxPage) {
        return true;
    }
    return false;
}

bool is_later_page(int a, int b) {
    // [GoodCode][STY-10] 두 요청의 페이지 번호를 비교
    return a > b;
}

bool is_same_ratio(double a, double b) {
    // [GoodCode][TYP-22] 허용 오차 이내인지 비교
    return std::fabs(a - b) < kRatioEpsilon;
}

bool is_last_page(PageLink* link) {
    // [GoodCode][NUL-05] 필드 값을 검사
    if (link->next == 0) {
        return true;
    }
    return false;
}

int count_visible_replies(const int* replyCounts, int n) {
    int found = 0;
    int visible = 0;
    for (int i = 0; i < n; ++i) {
        // [GoodCode][STY-28] 비교식을 괄호로 묶어 대입 의도를 분명히 함
        found = (replyCounts[i] > 0);
        if (found) {
            visible++;
        }
    }
    return visible;
}

long sum_view_counts(const long* counts, int count) {
    long total = 0;
    for (int i = 0; i < count; i++) {
        // [GoodCode][DCL-10] 매개변수와 다른 이름 사용
        long views = counts[i];
        total += views;
    }
    return total;
}

int earned_points(const int* orders, int n) {
    int point = 0;
    for (int i = 0; i < n; i++) {
        // [GoodCode][DCL-10] 다른 이름 사용
        int earned = orders[i] / 100;
        point += earned;
    }
    return point;
}

int parse_page_number(const std::string& text) {
    long value = 0;
    if (!text::parse_positive_long(text::trim(text), &value) || value > kMaxPageNumber) {
        throw BoardError(ERR_INVALID_INPUT, "페이지 번호가 올바르지 않습니다.");
    }
    return static_cast<int>(value);
}

int page_or_first(const std::string& text) {
    try {
        return parse_page_number(text);
    // [GoodCode][EXC-22] const 참조로 catch
    } catch (const BoardError& error) {
        logging::write(logging::LEVEL_DEBUG, "bad page number (%d)", static_cast<int>(error.code()));
        return 1;
    }
}

int page_or_none(const std::string& text) {
    try {
        return parse_page_number(text);
    } catch (const std::bad_alloc&) {
        return -1;
    // [GoodCode][EXC-23] catch 한 예외 객체를 해제
    } catch (BoardError* error) {
        logging::write(logging::LEVEL_DEBUG, "bad page number: %s", error->what());
        delete error;
        return 0;
    }
}

std::string list_page_links(const std::vector<std::string>& labels) {
    std::string out;
    if (labels.empty()) {
        return out;
    }
    std::size_t idx = 0;
    while (idx < labels.size()) {
        if (labels[idx].empty()) {
            idx++;
            // [GoodCode][CTL-09] 실제 반복 조건(while)을 사용하므로 continue 가 다음 반복으로 이어진다
            continue;
        }
        out.append(labels[idx]);
        out.append(" ");
        idx++;
    }
    return out;
}

std::string page_owner_label(MemberRole role) {
    char label[32];
    // [GoodCode][COL-28] 함수가 요구하는 크기(32)로 배열 선언
    permission::role_label(label, role);
    return std::string(label);
}

const char* page_mode(int flags) {
    int mode = permission::POLICY_OPEN;
    if (permission::has_any(flags, permission::PERM_MODERATE)) {
        mode = permission::POLICY_REVIEW;
    }
    // [GoodCode][STY-29] 동등 비교 연산자(==) 사용
    if (mode == permission::POLICY_OPEN) {
        return "normal";
    }
    return "moderated";
}

char* make_page_buffer(std::size_t length) {
    return static_cast<char*>(std::calloc(length + 1, sizeof(char)));
}

void release_page_buffer(char* buffer) {
    // [GoodCode][NUL-11] NULL 검사 없이 바로 해제
    free(buffer);
}

}  // namespace paging
}  // namespace board
