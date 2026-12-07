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