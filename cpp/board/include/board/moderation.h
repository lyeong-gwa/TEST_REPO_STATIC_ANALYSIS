// 신고 처리와 제재 (운영 기능)
#ifndef BOARD_MODERATION_H
#define BOARD_MODERATION_H

#include <cstddef>
#include <string>
#include <vector>

#include "domain.h"

namespace board {
namespace moderation {

enum ReportReason { REASON_SPAM = 0, REASON_ABUSE = 1, REASON_ADS = 2, REASON_OTHER = 3 };
enum ReportState { REPORT_OPEN = 0, REPORT_REVIEWING = 1, REPORT_RESOLVED = 2, REPORT_DISMISSED = 3 };
enum Severity { SEVERITY_LOW = 0, SEVERITY_MID = 1, SEVERITY_HIGH = 2 };
enum Escalation { ESCALATE_NONE = 0, ESCALATE_TEAM = 1, ESCALATE_ADMIN = 2 };

// 게시글 신고 한 건
class Report {
public:
    Report(long id, long postId);
    explicit Report(long id);

    long id() const { return id_; }
    long postId() const { return postId_; }

    ReportState state = REPORT_OPEN;
    ReportReason reason = REASON_OTHER;
    Severity severity = SEVERITY_LOW;
    Escalation escalation = ESCALATE_NONE;

private:
    long id_ = 0;
    long postId_ = 0;
};

// 신고 목록 한 줄 (목록 화면용)
struct ReportLine {
    long id;
    int state;
};

// 신고 처리 대기열 (연결 리스트)
struct ReportNode {
    long id;
    ReportNode* next;
};

int count_open_reports(const std::vector<Report>& reports);
bool is_newer_report(long a, long b);
bool is_waiting(const Report& report);
bool needs_escalation(const Report& report, bool repeatOffender, bool pinnedPost, int reportCount, bool notice);
std::string describe_report(const Report& report);
void resolve_row(ReportLine& row);
bool is_last_node(ReportNode* node);
int suspension_days(Severity severity);
bool is_urgent(const Report& report);

// 신고 사유 문자열 파싱 (spam / abuse / ads / other). 알 수 없는 값이면 BoardError.
ReportReason parse_reason(const std::string& text);
ReportReason reason_or_other(const std::string& text);
ReportReason reason_or_spam(const std::string& text);

int total_reports(const int* counts, int limit);
int report_score(const int* weights, int n);
bool is_within_window(int from, int at, int to);

std::string first_open_summary(const std::vector<Report>& reports);
std::string reporter_label(MemberRole role);
const char* sanction_name(const Report& report);

// 신고 증빙 텍스트 복사본 (호출자가 release_evidence 로 해제)
char* copy_evidence(const std::string& text);
void release_evidence(char* evidence);

}  // namespace moderation
}  // namespace board

#endif
