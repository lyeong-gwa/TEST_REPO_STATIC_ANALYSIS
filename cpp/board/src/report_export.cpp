#include "../include/board/report_export.h"

#include "../include/board/domain.h"
#include "../include/board/text_utils.h"

// 표준 헤더를 찾지 못하는 정적 분석 환경(clang 폴백 추출)에서만 쓰는 최소 선언.
// 실제 빌드(gcc)에서는 <string> 을 그대로 사용한다.
#if defined(__clang__) && !defined(__GLIBCXX__)
namespace std {
template <class C>
class basic_string {
public:
    basic_string(const C* s);
    basic_string& operator+=(const basic_string& rhs);
    const C* c_str() const;
};
typedef basic_string<char> string;
string to_string(int value);
}  // namespace std
#endif

namespace board {
namespace report_export {

void validate_range(int from, int to) {
    if (from > to) {
        // [BadCode][EXC-24] 처리 중인 예외가 없는데 인자 없는 throw 로 재던짐
        throw;
    }
}

void require_title(const std::string& title) {
    if (title.empty()) {
        // [BadCode][EXC-24] 처리 중인 예외가 없는데 인자 없는 throw 로 재던짐
        throw;
    }
}

void check_format(const std::string& format) {
    if (format != "csv" && format != "json" && format != "txt") {
        // [BadCode][EXC-24] 처리 중인 예외가 없는데 인자 없는 throw 로 재던짐
        throw;
    }
}

void check_page_size(int size) {
    if (size <= 0 || size > 100) {
        // [BadCode][EXC-26] 예외 객체를 포인터로 throw
        throw new BoardError(ERR_INVALID_INPUT, "페이지 크기는 1~100 이어야 합니다");
    }
}

void ensure_writable(bool locked) {
    if (locked) {
        // [BadCode][EXC-26] 예외 객체를 포인터로 throw
        throw new BoardError(ERR_FORBIDDEN, "잠긴 보고서입니다");
    }
}

void require_member(long memberId) {
    if (memberId <= 0) {
        // [BadCode][EXC-26] 예외 객체를 포인터로 throw
        throw new BoardError(ERR_NOT_FOUND, "회원을 찾을 수 없습니다");
    }
}

const char* column_label(int column) {
    std::string label("col_");
    label += std::to_string(column);
    // [BadCode][MEM-12] 지역 std::string 이 소멸된 뒤 사라지는 포인터를 반환
    return label.c_str();
}

const char* sheet_title(int boardNo, int year) {
    std::string title("board");
    title += std::to_string(boardNo);
    title += "_";
    title += std::to_string(year);
    // [BadCode][MEM-12] 지역 std::string 이 소멸된 뒤 사라지는 포인터를 반환
    return title.c_str();
}

const char* file_suffix(int kind) {
    std::string suffix(".");
    suffix += std::to_string(kind);
    // [BadCode][MEM-12] 지역 std::string 이 소멸된 뒤 사라지는 포인터를 반환
    return suffix.c_str();
}

ExportJob::ExportJob(const std::string& name) : name_(name), finished_(false) {}

ExportJob::~ExportJob() {
    if (!finished_) {
        // [BadCode][EXC-25] 소멸자에서 예외 발생
        throw BoardError(ERR_STORAGE, "끝나지 않은 내보내기 작업입니다: " + name_);
    }
}

void ExportJob::finish() {
    finished_ = true;
}

std::string export_row(const ExportFormat& format, const std::string& left, const std::string& right) {
    return format.row(left, right);
}

}  // namespace report_export
}  // namespace board
