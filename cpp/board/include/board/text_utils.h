// 문자열 유틸리티와 로깅
// legacy 모듈(gnu++98)에서도 포함하므로 C++98 문법만 쓴다.
#ifndef BOARD_TEXT_UTILS_H
#define BOARD_TEXT_UTILS_H

#include <cstddef>
#include <cstdio>
#include <ctime>
#include <string>
#include <vector>

namespace board {
namespace text {

std::string trim(const std::string& value);
std::string to_lower_ascii(const std::string& value);
std::vector<std::string> split(const std::string& value, char delimiter);
std::string join(const std::vector<std::string>& parts, const std::string& delimiter);
std::string escape_html(const std::string& value);
std::string abbreviate(const std::string& value, std::size_t maxLength);
bool contains_ignore_case(const std::string& haystack, const std::string& needle);
std::string highlight(const std::string& text, const std::string& keyword);

// 양의 정수 파싱. 실패하면 false.
bool parse_positive_long(const std::string& value, long* out);

// 구 게시판 단축 주소(base36) 코드를 게시글 번호로 바꾼다. 실패하면 0.
long decode_short_code(const std::string& code);

// 길이 검사. 문제가 없으면 빈 문자열, 있으면 사용자에게 보여 줄 메시지.
std::string check_length(const std::string& field, const std::string& value, std::size_t maxLength);

}  // namespace text

namespace logging {

enum Level { LEVEL_DEBUG = 0, LEVEL_INFO = 1, LEVEL_WARN = 2, LEVEL_ERROR = 3 };

void set_level(Level level);
Level level();

// 테스트에서 로그를 모으기 위한 출력 대상. NULL 이면 표준 오류로 쓴다.
void set_sink(std::vector<std::string>* sink);

std::string format(const char* fmt, ...);
void write(Level level, const char* fmt, ...);

// BOARD_TRACE 환경변수가 있을 때만 출력되는 상세 추적 로그
bool trace_enabled();
void trace(const char* fmt, ...);

// 구 관리도구 형식("[시각] 메시지")의 한 줄을 만든다.
std::string legacy_line(const char* fmt, ...);

// 원시 파일 핸들로 로그를 쓴다 (CLI --verbose).
void write_raw(std::FILE* out, const char* fmt, ...);

// 범위 시간 측정. 소멸 시 debug 로그를 남긴다.
class ScopedTimer {
public:
    explicit ScopedTimer(const char* label);
    ~ScopedTimer();

private:
    ScopedTimer(const ScopedTimer&);
    ScopedTimer& operator=(const ScopedTimer&);

    const char* label_;
    std::clock_t started_;
};

}  // namespace logging
}  // namespace board

#endif
