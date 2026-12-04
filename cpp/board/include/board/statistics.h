// 관리자 통계와 구 관리도구용 콘솔 리포트
// legacy 모듈(gnu++98)에서도 포함하므로 C++98 문법만 쓴다.
#ifndef BOARD_STATISTICS_H
#define BOARD_STATISTICS_H

#include <cstddef>
#include <string>
#include <utility>
#include <vector>

#include "board/domain.h"

namespace board {

class BoardStore;

struct StatisticsSnapshot {
    long members;
    long posts;
    long comments;
    std::vector<DailyCount> daily;
    std::vector<std::pair<std::string, long> > topAuthors;
    std::string generatedAt;

    StatisticsSnapshot() : members(0), posts(0), comments(0) {}
};

class StatisticsService {
public:
    explicit StatisticsService(const BoardStore& store);

    StatisticsSnapshot snapshot(std::size_t topCount) const;
    std::string category_report() const;
    static int percent(long part, long total);
    static double average_per_day(const StatisticsSnapshot& snapshot);

private:
    const BoardStore& store_;
};

namespace legacy {

// 구 관리도구 형식의 고정폭 리포트. maxRows 를 넘는 일별 행은 생략하고 *truncated 를 true 로 둔다.
std::string render_report(const StatisticsSnapshot& snapshot, std::size_t maxRows, bool* truncated);
void print_report(const StatisticsSnapshot& snapshot);
void print_banner();
// "on"/"off" 계열 옵션 문자열 해석. 모르는 값이면 false 를 돌려주고 *value 를 false 로 둔다.
bool parse_flag(const char* text, bool* value);

}  // namespace legacy
}  // namespace board

#endif
