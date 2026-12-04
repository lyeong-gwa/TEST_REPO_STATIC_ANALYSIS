#include "board/audit_log.h"

#include <unistd.h>

#include <cstdarg>
#include <cstdio>
#include <cstdlib>
#include <cstring>
#include <fstream>
#include <memory>

#include "board/board_store.h"
#include "board/text_utils.h"

namespace board {

namespace {

const int kHours = 24;
const std::size_t kLineMax = 512;
const char* const kRotatedMark = "#ROTATED";

std::string clean_field(const std::string& value) {
    std::string out;
    for (std::size_t i = 0; i < value.size(); ++i) {
        char c = value[i];
        out.push_back(c == '|' || c == '\n' || c == '\r' ? '/' : c);
    }
    return out;
}

std::string escape_legacy_field(const std::string& value) {
    char* buffer = new char[value.size() + 1];
    if (buffer == nullptr) {
        return std::string();
    }
    for (std::size_t i = 0; i < value.size(); ++i) {
        buffer[i] = value[i] == ';' ? ',' : value[i];
    }
    buffer[value.size()] = '\0';
    std::string result(buffer);
    // [GoodCode][MEM-02] new[] 로 할당하고 짝이 맞는 delete[] 로 해제
    delete[] buffer;
    return result;
}

std::string describe(const char* pattern, ...) {
    char text[kLineMax] = {0};
    va_list args;
    // [GoodCode][VAR-04] va_start 의 기준 인자는 형식 문자열(const char*) 파라미터
    va_start(args, pattern);
    std::vsnprintf(text, sizeof(text), pattern, args);
    va_end(args);
    return std::string(text);
}

bool parse_line(const std::string& line, AuditEvent* event) {
    std::vector<std::string> parts;
    std::string::size_type from = 0;
    for (int i = 0; i < 3; ++i) {
        std::string::size_type bar = line.find('|', from);
        if (bar == std::string::npos) {
            return false;
        }
        parts.push_back(line.substr(from, bar - from));
        from = bar + 1;
    }
    parts.push_back(line.substr(from));
    long actor = 0;
    if (!text::parse_positive_long(parts[1], &actor)) {
        actor = 0;
    }
    event->at = parts[0];
    event->actorId = actor;
    event->action = parts[2];
    event->target = parts[3];
    return true;
}

}  // namespace

AuditLog::AuditLog(const std::string& path) : path_(path), tailRead_(-1), tailWrite_(-1) {}

AuditLog::~AuditLog() {
    if (tailRead_ >= 0) {
        ::close(tailRead_);
    }
    if (tailWrite_ >= 0) {
        ::close(tailWrite_);
    }
}

void AuditLog::record(long actorId, const std::string& action, const std::string& target) {
    std::ofstream out(path_.c_str(), std::ios::app);
    if (!out) {
        logging::write(logging::LEVEL_ERROR, "audit log not writable: %s", path_.c_str());
        return;
    }
    std::string line = now_text();
    line.push_back('|');
    line.append(logging::format("%ld", actorId));
    line.push_back('|');
    line.append(clean_field(action));
    line.push_back('|');
    line.append(clean_field(target));
    out << line << '\n';
    if (tailWrite_ >= 0) {
        line.push_back('\n');
        ssize_t written = ::write(tailWrite_, line.data(), line.size());
        (void)written;
    }
}

void AuditLog::recordf(long actorId, const char* action, const char* fmt, ...) {
    char target[kLineMax] = {0};
    va_list args;
    // [GoodCode][VAR-02] va_start 로 초기화한 뒤 사용
    va_start(args, fmt);
    std::vsnprintf(target, sizeof(target), fmt, args);
    va_end(args);
    record(actorId, std::string(action), std::string(target));
}

std::vector<AuditEvent> AuditLog::read_all() const {
    std::vector<AuditEvent> events;
    std::ifstream in(path_.c_str());
    std::string line;
    while (std::getline(in, line)) {
        if (line.empty() || line[0] == '#') {
            continue;
        }
        AuditEvent event;
        if (parse_line(line, &event)) {
            events.push_back(event);
        }
    }
    return events;
}

std::vector<AuditEvent> AuditLog::tail(std::size_t count) const {
    std::vector<AuditEvent> all = read_all();
    std::vector<AuditEvent> result;
    if (count == 0 || all.empty()) {
        return result;
    }
    std::size_t take = count < all.size() ? count : all.size();
    // [GoodCode][MEM-06] 배열은 unique_ptr<AuditEvent[]> 로 관리
    std::unique_ptr<AuditEvent[]> window(new AuditEvent[take]);
    for (std::size_t i = 0; i < take; ++i) {
        window[i] = all[all.size() - take + i];
    }
    for (std::size_t i = 0; i < take; ++i) {
        result.push_back(window[i]);
    }
    return result;
}

std::vector<int> AuditLog::hourly_histogram() const {
    // [GoodCode][MEM-01] malloc 크기에 sizeof(int) 사용
    int* buckets = static_cast<int*>(std::malloc(kHours * sizeof(int)));
    std::vector<int> result;
    if (buckets == nullptr) {
        return result;
    }
    for (int h = 0; h < kHours; ++h) {
        buckets[h] = 0;
    }
    std::vector<AuditEvent> events = read_all();
    for (std::size_t i = 0; i < events.size(); ++i) {
        // 형식: YYYY-MM-DDTHH:MM:SSZ
        const std::string& at = events[i].at;
        if (at.size() >= 13) {
            int hour = (at[11] - '0') * 10 + (at[12] - '0');
            if (hour >= 0 && hour < kHours) {
                buckets[hour] += 1;
            }
        }
    }
    result.assign(buckets, buckets + kHours);
    std::free(buckets);
    return result;
}

bool AuditLog::export_legacy(const std::string& outPath) const {
    std::vector<AuditEvent> events = read_all();
    std::FILE* fp = std::fopen(outPath.c_str(), "w+");
    if (fp == nullptr) {
        return false;
    }
    std::fseek(fp, 0, SEEK_SET);
    std::string header = describe("AUDIT-EXPORT;%lu;%s", static_cast<unsigned long>(events.size()), path_.c_str());
    std::fputs(header.c_str(), fp);
    std::fputc('\n', fp);
    for (std::size_t i = 0; i < events.size(); ++i) {
        std::string line = legacy_format(events[i]);
        std::fputs(line.c_str(), fp);
        std::fputc('\n', fp);
    }
    std::fseek(fp, 0, SEEK_SET);
    char check[kLineMax] = {0};
    // [GoodCode][API-11] 읽기/쓰기 모드("w+")로 연 파일에서 되읽기
    bool ok = std::fgets(check, sizeof(check), fp) != nullptr;
    std::fclose(fp);
    return ok && std::strncmp(check, "AUDIT-EXPORT", 12) == 0;
}

bool AuditLog::mark_rotated() const {
    std::FILE* fp = std::fopen(path_.c_str(), "r+");
    if (fp == nullptr) {
        return false;
    }
    char head[16] = {0};
    std::fseek(fp, 0, SEEK_SET);
    std::size_t got = std::fread(head, 1, std::strlen(kRotatedMark), fp);
    bool already = got == std::strlen(kRotatedMark) && std::strncmp(head, kRotatedMark, got) == 0;
    if (!already) {
        std::fseek(fp, 0, SEEK_SET);
        // [GoodCode][API-12] fseek 로 위치를 다시 지정한 뒤 쓰기
        std::fputs(kRotatedMark, fp);
    }
    std::fclose(fp);
    return !already;
}

bool AuditLog::append_marker(const std::string& note) const {
    std::FILE* fp = std::fopen(path_.c_str(), "ab");
    if (fp == nullptr) {
        return false;
    }
    std::fseek(fp, 0, SEEK_END);
    std::string line("#MARK ");
    line.append(clean_field(note));
    line.push_back('\n');
    // [GoodCode][API-13] 추가 모드("ab")로 연 파일에 쓰기
    bool ok = std::fputs(line.c_str(), fp) >= 0;
    std::fclose(fp);
    return ok;
}

int AuditLog::open_tail_channel() {
    if (tailRead_ >= 0) {
        return tailRead_;
    }
    // [GoodCode][API-07] pipe 에는 원소 2개짜리 배열을 넘긴다
    int channel[2];
    if (::pipe(channel) != 0) {
        return -1;
    }
    tailRead_ = channel[0];
    tailWrite_ = channel[1];
    return tailRead_;
}

std::string AuditLog::legacy_format(const AuditEvent& event) {
    char line[kLineMax] = {0};
    std::snprintf(line, sizeof(line), "%s;%ld", event.at.c_str(), event.actorId);
    std::string action = escape_legacy_field(event.action);
    std::string target = escape_legacy_field(event.target);
    char full[kLineMax * 2] = {0};
    // [GoodCode][API-08] 별도 출력 버퍼와 크기를 지정한 snprintf 사용
    std::snprintf(full, sizeof(full), "%s;%s;%s", line, action.c_str(), target.c_str());
    return std::string(full);
}

}  // namespace board
