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
        // [GoodCode][EXC-24] 새 예외 객체를 던짐
        throw BoardError(ERR_INVALID_INPUT, "시작 번호가 끝 번호보다 클 수 없습니다");
    }
}

void require_title(const std::string& title) {
    if (title.empty()) {
        // [GoodCode][EXC-24] 새 예외 객체를 던짐
        throw BoardError(ERR_INVALID_INPUT, "보고서 제목이 필요합니다");
    }
}

void check_format(const std::string& format) {
    if (format != "csv" && format != "json" && format != "txt") {
        // [GoodCode][EXC-24] 새 예외 객체를 던짐
        throw BoardError(ERR_INVALID_INPUT, "지원하지 않는 형식입니다");
    }
}

void check_page_size(int size) {
    if (size <= 0 || size > 100) {
        // [GoodCode][EXC-26] 예외 객체를 값으로 throw
        throw BoardError(ERR_INVALID_INPUT, "페이지 크기는 1~100 이어야 합니다");
    }
}

void ensure_writable(bool locked) {
    if (locked) {
        // [GoodCode][EXC-26] 예외 객체를 값으로 throw
        throw BoardError(ERR_FORBIDDEN, "잠긴 보고서입니다");
    }
}

void require_member(long memberId) {
    if (memberId <= 0) {
        // [GoodCode][EXC-26] 예외 객체를 값으로 throw
        throw BoardError(ERR_NOT_FOUND, "회원을 찾을 수 없습니다");
    }
}

std::string column_label(int column) {
    std::string label("col_");
    label += std::to_string(column);
    // [GoodCode][MEM-12] std::string 을 값으로 반환
    return label;
}

std::string sheet_title(int boardNo, int year) {
    std::string title("board");
    title += std::to_string(boardNo);
    title += "_";
    title += std::to_string(year);
    // [GoodCode][MEM-12] std::string 을 값으로 반환
    return title;
}

std::string file_suffix(int kind) {
    std::string suffix(".");
    suffix += std::to_string(kind);
    // [GoodCode][MEM-12] std::string 을 값으로 반환
    return suffix;
}

ExportJob::ExportJob(const std::string& name) : name_(name), finished_(false) {}

ExportJob::~ExportJob() {
    if (!finished_) {
        // [GoodCode][EXC-25] 소멸자에서는 예외를 던지지 않고 로그만 남김
        logging::write(logging::LEVEL_WARN, "끝나지 않은 내보내기 작업입니다: %s", name_.c_str());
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
