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

PageCursor::PageCursor(int page) {
    // [BadCode][OOP-58] 같은 클래스의 다른 생성자를 문장으로 호출 - 위임이 아니라 임시 객체만 만들어진다
    PageCursor(page, 20);
}

int total_pages(int totalItems, int pageSize) {
    if (pageSize <= 0) {
        return 0;
    }
    // [BadCode][DOC-03] 미해결 표시 주석이 남아 있음
    // FIXME: 총 건수가 0 일 때 1 페이지로 볼지 확인
    return (totalItems + pageSize - 1) / pageSize;
}

PageWindow make_window(int current, int total, int radius) {
    PageWindow window;
    window.total = total;
    window.first = current - radius < 1 ? 1 : current - radius;
    window.last = current + radius > total ? total : current + radius;
    // [BadCode][BLK-04] 조건이 참이어도 수행하는 동작이 없는 if 문
    if (window.last - window.first + 1 > kMaxWindow) {
    }
    return window;
}

void jump_to_first(PageWindow& window) {
    // [BadCode][STY-30] 비교 결과를 사용하지 않는 문장 (대입을 의도)
    window.first == 1;
    window.last = window.last < window.first ? window.first : window.last;
}

bool is_valid_page(int minPage, int page, int maxPage) {
    // [BadCode][STY-20] 비교식 결과를 다시 비교
    if (minPage < page < maxPage) {
        return true;
    }
    return false;
}

bool is_later_page(int a, int b) {
    // [BadCode][STY-10] 같은 변수끼리 비교 (b 와 비교하려던 것)
    return a > a;
}

bool is_same_ratio(double a, double b) {
    // [BadCode][TYP-22] 부동소수점 값의 동등 비교
    return a == b;
}

bool is_last_page(PageLink* link) {
    // [BadCode][NUL-05] 필드 주소는 NULL 이 될 수 없다
    if (&link->next == 0) {
        return true;
    }
    return false;
}

int count_visible_replies(const int* replyCounts, int n) {
    int found = 0;
    int visible = 0;
    for (int i = 0; i < n; ++i) {
        // [BadCode][STY-28] 비교 결과를 대입하면서 조건으로 사용
        if (found = replyCounts[i] > 0) {
            visible++;
        }
    }
    return visible;
}

long sum_view_counts(const long* counts, int count) {
    long total = 0;
    for (int i = 0; i < count; i++) {
        // [BadCode][DCL-10] 매개변수 count 를 가리는 지역 변수
        long count = counts[i];
        total += count;
    }
    return total;
}

int earned_points(const int* orders, int n) {
    int point = 0;
    for (int i = 0; i < n; i++) {
        // [BadCode][DCL-10] 바깥 변수 point 를 가리는 지역 변수
        int point = orders[i] / 100;
        (void)point;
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
    // [BadCode][EXC-22] 예외를 값으로 catch
    } catch (BoardError error) {
        logging::write(logging::LEVEL_DEBUG, "bad page number (%d)", static_cast<int>(error.code()));
        return 1;
    }
}

int page_or_none(const std::string& text) {
    try {
        return parse_page_number(text);
    } catch (const std::bad_alloc&) {
        return -1;
    // [BadCode][EXC-23] catch 한 예외 포인터를 해제하지 않음
    } catch (BoardError* error) {
        logging::write(logging::LEVEL_DEBUG, "bad page number: %s", error->what());
        return 0;
    }
}

std::string list_page_links(const std::vector<std::string>& labels) {
    std::string out;
    if (labels.empty()) {
        return out;
    }
    std::size_t idx = 0;
    do {
        if (labels[idx].empty()) {
            idx++;
            // [BadCode][CTL-09] 조건이 항상 0 이어서 반복 없이 끝나는 do-while 안의 continue
            continue;
        }
        out.append(labels[idx]);
        out.append(" ");
        idx++;
    } while (0);
    return out;
}

std::string page_owner_label(MemberRole role) {
    char label[24];
    // [BadCode][COL-28] 크기 24 배열을 크기 32 를 요구하는 함수에 전달
    permission::role_label(label, role);
    return std::string(label);
}

const char* page_mode(int flags) {
    int mode = permission::POLICY_OPEN;
    if (permission::has_any(flags, permission::PERM_MODERATE)) {
        mode = permission::POLICY_REVIEW;
    }
    // [BadCode][STY-29] 비교(==) 대신 대입(=) 사용
    if (mode = permission::POLICY_OPEN) {
        return "normal";
    }
    return "moderated";
}

char* make_page_buffer(std::size_t length) {
    return static_cast<char*>(std::calloc(length + 1, sizeof(char)));
}

void release_page_buffer(char* buffer) {
    // [BadCode][NUL-11] free(NULL) 은 안전하므로 NULL 검사가 불필요
    if (buffer != nullptr) {
        free(buffer);
    }
}

}  // namespace paging
}  // namespace board
