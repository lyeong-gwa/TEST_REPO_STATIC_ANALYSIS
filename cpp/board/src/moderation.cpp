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

}  // namespace

Report::Report(long id, long postId) : id_(id), postId_(postId) {}

Report::Report(long id) {
    // [BadCode][OOP-58] 같은 클래스의 다른 생성자를 문장으로 호출 - 위임이 아니라 임시 객체만 만들어진다
    Report(id, 0);
}

int count_open_reports(const std::vector<Report>& reports) {
    int flagged = 0;
    int total = 0;
    for (std::size_t i = 0; i < reports.size(); ++i) {
        const Report& current = reports[i];
        // [BadCode][STY-28] 비교 결과를 대입하면서 조건으로 사용
        if (flagged = current.state == REPORT_OPEN) {
            total++;
        }
    }
    return total;
}

bool is_newer_report(long a, long b) {
    // [BadCode][STY-10] 같은 변수끼리 비교 (b 와 비교하려던 것)
    return a > a;
}

bool is_waiting(const Report& report) {
    ReportState state = report.state;
    // [BadCode][STY-29] 비교(==) 대신 대입(=) 사용
    if (state = REPORT_REVIEWING) {
        return true;
    }
    return false;
}

bool needs_escalation(const Report& report, bool repeatOffender, bool pinnedPost, int reportCount, bool notice) {
    bool high = report.severity == SEVERITY_HIGH;
    bool mid = report.severity == SEVERITY_MID;
    bool abuse = report.reason == REASON_ABUSE;
    // [BadCode][CTL-27] 논리 연산자가 6개를 넘는 복잡한 조건식
    if ((high && repeatOffender) || (high && pinnedPost) || (mid && reportCount >= kEscalateCount) ||
        (abuse && repeatOffender) || (abuse && notice) || (mid && pinnedPost && notice)) {
        return true;
    }
    return false;
}

// [BadCode][FUN-17] 규모가 큰 switch 문이 한 블록에 4개
std::string describe_report(const Report& report) {
    std::string text;
    switch (report.reason) {
        case REASON_SPAM:
            text.append("스팸");
            break;
        case REASON_ABUSE:
            text.append("욕설");
            break;
        case REASON_ADS:
            text.append("광고");
            break;
        default:
            text.append("기타");
            break;
    }
    switch (report.state) {
        case REPORT_REVIEWING:
            text.append(" / 검토중");
            break;
        case REPORT_RESOLVED:
            text.append(" / 처리완료");
            break;
        case REPORT_DISMISSED:
            text.append(" / 반려");
            break;
        default:
            text.append(" / 접수");
            break;
    }
    switch (report.severity) {
        case SEVERITY_HIGH:
            text.append(" / 높음");
            break;
        case SEVERITY_MID:
            text.append(" / 보통");
            break;
        default:
            text.append(" / 낮음");
            break;
    }
    switch (report.escalation) {
        case ESCALATE_TEAM:
            text.append(" / 운영팀");
            break;
        case ESCALATE_ADMIN:
            text.append(" / 관리자");
            break;
        default:
            text.append(" / 없음");
            break;
    }
    return text;
}

void resolve_row(ReportLine& row) {
    // [BadCode][STY-30] 비교 결과를 사용하지 않는 문장 (대입을 의도)
    row.state == REPORT_RESOLVED;
}

bool is_last_node(ReportNode* node) {
    // [BadCode][NUL-05] 필드 주소는 NULL 이 될 수 없다
    if (&node->next == 0) {
        return true;
    }
    return false;
}

int suspension_days(Severity severity) {
    if (severity == SEVERITY_HIGH) {
        return 30;
    }
    // [BadCode][DOC-03] 미해결 표시 주석이 남아 있음
    // FIXME: 운영 정책이 확정되면 일수를 조정할 것
    return severity == SEVERITY_MID ? 7 : 3;
}

bool is_urgent(const Report& report) {
    if (report.severity == SEVERITY_LOW) {
        // [BadCode][BLK-04] 조건이 참이어도 수행하는 동작이 없는 if 문
        if (report.escalation != ESCALATE_NONE) {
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
    // [BadCode][EXC-22] 예외를 값으로 catch
    } catch (BoardError error) {
        logging::write(logging::LEVEL_DEBUG, "unknown report reason (%d)", static_cast<int>(error.code()));
        return REASON_OTHER;
    }
}

ReportReason reason_or_spam(const std::string& text) {
    try {
        return parse_reason(text);
    } catch (const std::bad_alloc&) {
        return REASON_OTHER;
    // [BadCode][EXC-23] catch 한 예외 포인터를 해제하지 않음
    } catch (BoardError* error) {
        logging::write(logging::LEVEL_DEBUG, "unknown report reason: %s", error->what());
        return REASON_SPAM;
    }
}

int total_reports(const int* counts, int limit) {
    int total = 0;
    for (int i = 0; i < limit; i++) {
        // [BadCode][DCL-10] 매개변수 limit 를 가리는 지역 변수
        int limit = counts[i];
        total += limit;
    }
    return total;
}

int report_score(const int* weights, int n) {
    int score = 0;
    for (int i = 0; i < n; i++) {
        // [BadCode][DCL-10] 바깥 변수 score 를 가리는 지역 변수
        int score = weights[i] * 2;
        (void)score;
    }
    return score;
}

bool is_within_window(int from, int at, int to) {
    // [BadCode][STY-20] 비교식 결과를 다시 비교
    if (from <= at <= to) {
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
    do {
        if (reports[idx].state != REPORT_OPEN) {
            idx++;
            // [BadCode][CTL-09] 조건이 항상 0 이어서 반복 없이 끝나는 do-while 안의 continue
            continue;
        }
        out.append(describe_report(reports[idx]));
        out.append("\n");
        idx++;
    } while (0);
    return out;
}

std::string reporter_label(MemberRole role) {
    char label[16];
    // [BadCode][COL-28] 크기 16 배열을 크기 32 를 요구하는 함수에 전달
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
    // [BadCode][NUL-11] free(NULL) 은 안전하므로 NULL 검사가 불필요
    if (evidence) {
        free(evidence);
    }
}

}  // namespace moderation
}  // namespace board
