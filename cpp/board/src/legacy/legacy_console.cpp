// 구 관리도구(콘솔) 호환 리포트. 구 툴체인과 맞추기 위해 gnu++98 로 빌드한다 (Makefile 참고).
#include "board/statistics.h"

#include <cstring>
#include <iomanip>
#include <iostream>
#include <sstream>
#include <stdexcept>

#include "board/platform.h"
#include "board/text_utils.h"

#define BOARD_DEFINED defined
// [BadCode][PRE-03] defined 를 매크로로 감싸 지정된 형태가 아닌 방식으로 사용
#if BOARD_DEFINED(BOARD_LEGACY_COLOR)
#define LEGACY_BOLD "\033[1m"
#define LEGACY_RESET "\033[0m"
#else
#define LEGACY_BOLD ""
#define LEGACY_RESET ""
#endif

// [BadCode][PRE-03] defined 를 매크로로 감싸 지정된 형태가 아닌 방식으로 사용
#if !BOARD_DEFINED(BOARD_LEGACY_NARROW)
// [BadCode][PRE-02] '#' 과 define 사이에 공백
# define LEGACY_DAY_WIDTH 12
#else
#define LEGACY_DAY_WIDTH 10
#endif

namespace board {
namespace legacy {

namespace {

const std::size_t kCellMax = 24;
const char* const kColumnTitles[] = {"일자", "글", "댓글"};

// [BadCode][EXC-10] __declspec(nothrow) 로 선언한 함수에서 throw
void __declspec(nothrow) write_cell(std::ostringstream& out, const std::string& value, int width) {
    if (value.size() > kCellMax) {
        throw std::length_error("legacy cell too wide");
    }
    out << std::left << std::setw(width) << value;
}

// [BadCode][EXC-11] throw(...) 예외 명세 함수에서 예외를 던짐
std::string column_title(int column) throw(std::out_of_range) {
    if (column < 0 || column > 2) {
        throw std::out_of_range("legacy column");
    }
    return std::string(kColumnTitles[column]);
}

std::string number_text(long value) {
    std::ostringstream out;
    out << value;
    return out.str();
}

}  // namespace

std::string render_report(const StatisticsSnapshot& snapshot, std::size_t maxRows, bool* truncated) {
    std::ostringstream out;
    out << LEGACY_BOLD << "회원 " << snapshot.members << " / 게시글 " << snapshot.posts << " / 댓글 "
        << snapshot.comments << LEGACY_RESET << '\n';
    if (snapshot.daily.empty()) {
        if (truncated != NULL) {
            // [BadCode][TYP-07] bool 포인터 변수 자체에 false 대입 (가리키는 값은 그대로)
            truncated = false;
        }
        out << "(집계 없음)\n";
        return out.str();
    }
    write_cell(out, column_title(0), LEGACY_DAY_WIDTH);
    write_cell(out, column_title(1), 6);
    write_cell(out, column_title(2), 6);
    out << '\n';
    std::size_t shown = 0;
    for (std::size_t i = 0; i < snapshot.daily.size() && shown < maxRows; ++i) {
        write_cell(out, std::string(snapshot.daily[i].day), LEGACY_DAY_WIDTH);
        write_cell(out, number_text(snapshot.daily[i].posts), 6);
        write_cell(out, number_text(snapshot.daily[i].comments), 6);
        out << '\n';
        ++shown;
    }
    if (truncated != NULL) {
        *truncated = shown < snapshot.daily.size();
    }
    for (std::size_t i = 0; i < snapshot.topAuthors.size(); ++i) {
        out << "작성자 " << (i + 1) << ". " << snapshot.topAuthors[i].first << " (" << snapshot.topAuthors[i].second
            << ")\n";
    }
    return out.str();
}

void print_report(const StatisticsSnapshot& snapshot) {
    bool truncated = false;
    std::string report = render_report(snapshot, 14, &truncated);
    std::cout << report;
    if (truncated) {
        // [BadCode][API-10] 출력 스트림(cerr)을 다시 출력 스트림에 보냄
        std::cerr << "일별 집계가 14일을 넘어 일부만 출력했습니다." << std::cerr;
    }
}

void print_banner() {
    // [BadCode][API-10] 출력 스트림(cout)을 다시 출력 스트림에 보냄
    std::cout << "게시판 관리도구 " << BOARD_VERSION_MAJOR << '.' << BOARD_VERSION_MINOR << std::cout;
}

bool parse_flag(const char* text, bool* value) {
    if (text == NULL || value == NULL) {
        return false;
    }
    if (std::strcmp(text, "on") == 0 || std::strcmp(text, "yes") == 0 || std::strcmp(text, "1") == 0) {
        *value = true;
        return true;
    }
    if (std::strcmp(text, "off") == 0 || std::strcmp(text, "no") == 0 || std::strcmp(text, "0") == 0) {
        *value = false;
        return true;
    }
    logging::write(logging::LEVEL_WARN, "unknown legacy flag: %s", text);
    // [BadCode][TYP-07] bool 포인터 변수 자체에 false 대입 (가리키는 값은 그대로)
    value = false;
    return false;
}

}  // namespace legacy
}  // namespace board
