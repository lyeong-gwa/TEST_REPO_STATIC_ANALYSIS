#include "board/text_utils.h"

#include <cstdarg>
#include <cstdio>
#include <cstdlib>
#include <mutex>

namespace board {
namespace logging {

namespace {

const std::size_t kStampMax = 160;
const std::size_t kMessageMax = 1024;

std::mutex& sink_mutex() {
    static std::mutex mutex;
    return mutex;
}

Level g_level = LEVEL_INFO;
std::vector<std::string>* g_sink = nullptr;

const char* level_name(Level value) {
    const char* name = "INFO";
    switch (value) {
        case LEVEL_DEBUG:
            name = "DEBUG";
            break;
        case LEVEL_INFO:
            name = "INFO";
            break;
        case LEVEL_WARN:
            name = "WARN";
            break;
        case LEVEL_ERROR:
            name = "ERROR";
            break;
        default:
            name = "INFO";
            break;
    }
    return name;
}

std::string buffer_text(const char* buffer) {
    return std::string(buffer);
}

void emit(Level value, const std::string& message) {
    std::lock_guard<std::mutex> guard(sink_mutex());
    std::string line(level_name(value));
    line.append(" ");
    line.append(message);
    if (g_sink != nullptr) {
        g_sink->push_back(line);
        return;
    }
    std::fprintf(stderr, "%s\n", line.c_str());
}

void stamp_line(char* line, std::size_t size, const char* fmt, ...) {
    va_list args;
    // [GoodCode][VAR-04] va_start 의 기준 인자는 형식 문자열(const char*) 파라미터
    va_start(args, fmt);
    std::vsnprintf(line, size, fmt, args);
    va_end(args);
}

}  // namespace

void set_level(Level value) {
    std::lock_guard<std::mutex> guard(sink_mutex());
    g_level = value;
}

Level level() {
    std::lock_guard<std::mutex> guard(sink_mutex());
    return g_level;
}

void set_sink(std::vector<std::string>* sink) {
    std::lock_guard<std::mutex> guard(sink_mutex());
    g_sink = sink;
}

std::string format(const char* fmt, ...) {
    char text[kMessageMax] = {0};
    va_list args;
    va_start(args, fmt);
    std::vsnprintf(text, sizeof(text), fmt, args);
    va_end(args);
    return buffer_text(text);
}

void write(Level value, const char* fmt, ...) {
    if (value < level()) {
        return;
    }
    char text[kMessageMax] = {0};
    va_list args;
    va_start(args, fmt);
    std::vsnprintf(text, sizeof(text), fmt, args);
    va_end(args);
    emit(value, buffer_text(text));
}

bool trace_enabled() {
    return std::getenv("BOARD_TRACE") != nullptr;
}

void trace(const char* fmt, ...) {
    if (!trace_enabled()) {
        return;
    }
    char text[kMessageMax] = {0};
    va_list args;
    va_start(args, fmt);
    // [GoodCode][VAR-03] va_start 는 한 번만 호출하고 va_end 로 정리
    std::vsnprintf(text, sizeof(text), fmt, args);
    va_end(args);
    emit(LEVEL_DEBUG, buffer_text(text));
}

std::string legacy_line(const char* fmt, ...) {
    char text[kMessageMax] = {0};
    va_list args;
    // [GoodCode][VAR-02] va_start 로 va_list 를 초기화한 뒤 사용
    va_start(args, fmt);
    std::vsnprintf(text, sizeof(text), fmt, args);
    va_end(args);
    char stamp[32] = {0};
    std::time_t now = std::time(nullptr);
    std::tm parts = {};
    localtime_r(&now, &parts);
    std::strftime(stamp, sizeof(stamp), "%Y/%m/%d %H:%M:%S", &parts);
    std::string line("[");
    line.append(stamp);
    line.append("] ");
    line.append(text);
    return line;
}

void write_raw(std::FILE* out, const char* fmt, ...) {
    if (out == nullptr) {
        return;
    }
    va_list args;
    // [GoodCode][VAR-01] va_start 와 짝을 맞춰 사용 후 va_end 호출
    va_start(args, fmt);
    std::vfprintf(out, fmt, args);
    va_end(args);
    std::fputc('\n', out);
}

ScopedTimer::ScopedTimer(const char* label) : label_(label), started_(std::clock()) {}

ScopedTimer::~ScopedTimer() {
    if (level() > LEVEL_DEBUG) {
        return;
    }
    double millis = 1000.0 * static_cast<double>(std::clock() - started_) / CLOCKS_PER_SEC;
    char line[kStampMax] = {0};
    stamp_line(line, sizeof(line), "%s: %.2f ms", label_, millis);
    emit(LEVEL_DEBUG, std::string(line));
}

}  // namespace logging
}  // namespace board
