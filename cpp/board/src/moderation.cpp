#include "../include/board/moderation.h"

#include <cstdlib>
#include <cstring>
#include <new>

#include "../include/board/permission.h"
#include "../include/board/text_utils.h"

// C 라이브러리의 해제 함수 (구 헤더와 호환되도록 직접 선언)
extern "C" void free(void* memory);

namespace board {
namespace moderation {

namespace {

const int kEscalateCount = 3;

// 항목별 표시 문구
const char* reason_text(ReportReason reason) {
    switch (reason) {
        case REASON_SPAM:
            return "스팸";
        case REASON_ABUSE:
            return "욕설";
        case REASON_ADS:
            return "광고";
        default:
            return "기타";
    }
}

const char* state_text(ReportState state) {
    switch (state) {
        case REPORT_REVIEWING:
            return "검토중";
        case REPORT_RESOLVED:
            return "처리완료";
        case REPORT_DISMISSED:
            return "반려";
        default:
            return "접수";
    }
}

const char* severity_text(Severity severity) {
    switch (severity) {
        case SEVERITY_HIGH:
            return "높음";
        case SEVERITY_MID:
            return "보통";
        default:
            return "낮음";
    }
}

const char* escalation_text(Escalation escalation) {
    switch (escalation) {
        case ESCALATE_TEAM:
            return "운영팀";
        case ESCALATE_ADMIN:
            return "관리자";
        default:
            return "없음";
    }
}

}  // namespace

Report::Report(long id, long postId) : id_(id), postId_(postId) {}

// [GoodCode][OOP-58] 초기화 목록에서 위임 생성자 사용
Report::Report(long id) : Report(id, 0) {}

int count_open_reports(const std::vector<Report>& reports) {
    int flagged = 0;
    int total = 0;
    for (std::size_t i = 0; i < reports.size(); ++i) {
        const Report& current = reports[i];
        // [GoodCode][STY-28] 비교식을 괄호로 묶어 대입 의도를 분명히 함
        flagged = (current.state == REPORT_OPEN);
        if (flagged) {
            total++;
        }
    }
    return total;
}

bool is_newer_report(long a, long b) {
    // [GoodCode][STY-10] 두 신고의 번호를 비교
    return a > b;
}

bool is_waiting(const Report& report) {
    ReportState state = report.state;
    // [GoodCode][STY-29] 동등 비교 연산자(==) 사용
    if (state == REPORT_REVIEWING) {
        return true;
    }
    return false;
}

bool needs_escalation(const Report& report, bool repeatOffender, bool pinnedPost, int reportCount, bool notice) {
    bool high = report.severity == SEVERITY_HIGH;
    bool mid = report.severity == SEVERITY_MID;
    bool abuse = report.reason == REASON_ABUSE;
    // [GoodCode][CTL-27] 조건을 심각도 단위로 나눠 이름을 붙임
    bool highCase = (high && repeatOffender) || (high && pinnedPost);
    bool midCase = (mid && reportCount >= kEscalateCount) || (mid && pinnedPost && notice);
    bool abuseCase = (abuse && repeatOffender) || (abuse && notice);
    return highCase || midCase || abuseCase;
}

// [GoodCode][FUN-17] 항목별 판단은 위의 도우미 함수로 분리하고 여기서는 조합만 한다
std::string describe_report(const Report& report) {
    std::string text;
    text.append(reason_text(report.reason));
    text.append(" / ").append(state_text(report.state));
    text.append(" / ").append(severity_text(report.severity));
    text.append(" / ").append(escalation_text(report.escalation));
    return text;
}

void resolve_row(ReportLine& row) {
    // [GoodCode][STY-30] 대입 연산자 사용
    row.state = REPORT_RESOLVED;
}

bool is_last_node(ReportNode* node) {
    // [GoodCode][NUL-05] 필드 값을 검사
    if (node->next == 0) {
        return true;
    }
    return false;
}

int suspension_days(Severity severity) {
    if (severity == SEVERITY_HIGH) {
        return 30;
    }
    // [GoodCode][DOC-03] 확정된 정책 값(보통 7일, 낮음 3일)임을 설명으로 남김
    // 운영 정책: 보통 7일, 낮음 3일
    return severity == SEVERITY_MID ? 7 : 3;
}

bool is_urgent(const Report& report) {
    if (report.severity == SEVERITY_LOW) {
        // [GoodCode][BLK-04] 조건에 맞는 처리(로그)를 구현
        if (report.escalation != ESCALATE_NONE) {
            logging::write(logging::LEVEL_DEBUG, "low severity report %ld escalated", report.id());
        }
        return false;
    }
    return true;
}

ReportReason parse_reason(const std::string& text) {
    std::string key = text::to_lower_ascii(text::trim(text));
    if (key == "spam") {
        return REASON_SPAM;
    }
    if (key == "abuse") {
        return REASON_ABUSE;
    }
    if (key == "ads") {
        return REASON_ADS;
    }
    if (key == "other") {
        return REASON_OTHER;
    }
    throw BoardError(ERR_INVALID_INPUT, "알 수 없는 신고 사유입니다.");
}

ReportReason reason_or_other(const std::string& text) {
    try {
        return parse_reason(text);
    // [GoodCode][EXC-22] const 참조로 catch
    } catch (const BoardError& error) {
        logging::write(logging::LEVEL_DEBUG, "unknown report reason (%d)", static_cast<int>(error.code()));
        return REASON_OTHER;
    }
}

ReportReason reason_or_spam(const std::string& text) {
    try {
        return parse_reason(text);
    } catch (const std::bad_alloc&) {
        return REASON_OTHER;
    // [GoodCode][EXC-23] catch 한 예외 객체를 해제
    } catch (BoardError* error) {
        logging::write(logging::LEVEL_DEBUG, "unknown report reason: %s", error->what());
        delete error;
        return REASON_SPAM;
    }
}

int total_reports(const int* counts, int limit) {
    int total = 0;
    for (int i = 0; i < limit; i++) {
        // [GoodCode][DCL-10] 매개변수와 다른 이름 사용
        int perDay = counts[i];
        total += perDay;
    }
    return total;
}

int report_score(const int* weights, int n) {
    int score = 0;
    for (int i = 0; i < n; i++) {
        // [GoodCode][DCL-10] 다른 이름 사용
        int weighted = weights[i] * 2;
        score += weighted;
    }
    return score;
}

bool is_within_window(int from, int at, int to) {
    // [GoodCode][STY-20] 논리 연산자로 범위 검사
    if (from <= at && at <= to) {
        return true;
    }
    return false;
}

std::string first_open_summary(const std::vector<Report>& reports) {
    std::string out;
    if (reports.empty()) {
        return out;
    }
    std::size_t idx = 0;
    while (idx < reports.size()) {
        if (reports[idx].state != REPORT_OPEN) {
            idx++;
            // [GoodCode][CTL-09] 실제 반복 조건(while)을 사용하므로 continue 가 다음 반복으로 이어진다
            continue;
        }
        out.append(describe_report(reports[idx]));
        out.append("\n");
        idx++;
    }
    return out;
}

std::string reporter_label(MemberRole role) {
    char label[32];
    // [GoodCode][COL-28] 함수가 요구하는 크기(32)로 배열 선언
    permission::role_label(label, role);
    return std::string(label);
}

const char* sanction_name(const Report& report) {
    int level = report.escalation == ESCALATE_NONE ? 1 : 2;
    if (level == 1) {
        return "warning";
    }
    return "suspension";
}

char* copy_evidence(const std::string& text) {
    char* copy = static_cast<char*>(std::malloc((text.size() + 1) * sizeof(char)));
    if (copy == nullptr) {
        return nullptr;
    }
    std::memcpy(copy, text.c_str(), text.size() + 1);
    return copy;
}

void release_evidence(char* evidence) {
    // [GoodCode][NUL-11] NULL 검사 없이 바로 해제
    free(evidence);
}

}  // namespace moderation
}  // namespace board
