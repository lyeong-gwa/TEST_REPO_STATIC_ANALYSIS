// 감사 로그 (파일에 한 줄씩 추가)
#ifndef BOARD_AUDIT_LOG_H
#define BOARD_AUDIT_LOG_H

#include <cstddef>
#include <string>
#include <vector>

#include "board/domain.h"

namespace board {

class AuditLog {
public:
    explicit AuditLog(const std::string& path);
    ~AuditLog();

    void record(long actorId, const std::string& action, const std::string& target);
    void recordf(long actorId, const char* action, const char* fmt, ...);
    std::vector<AuditEvent> read_all() const;
    std::vector<AuditEvent> tail(std::size_t count) const;
    std::vector<int> hourly_histogram() const;
    const std::string& path() const { return path_; }

    // 구 감사 시스템 연동 (관리 CLI 전용)
    bool export_legacy(const std::string& outPath) const;
    bool mark_rotated() const;
    bool append_marker(const std::string& note) const;
    int open_tail_channel();

    static std::string legacy_format(const AuditEvent& event);

private:
    AuditLog(const AuditLog&);
    AuditLog& operator=(const AuditLog&);

    std::string path_;
    int tailRead_;
    int tailWrite_;
};

}  // namespace board

#endif
