// 회원 활동 지표: 포인트, 게시글 반응, 첨부 용량
#ifndef BOARD_ENGAGEMENT_H
#define BOARD_ENGAGEMENT_H

#include <string>

namespace board {

namespace points {
struct PointEntry;
}
namespace reactions {
struct ReactionCount;
}
namespace quota {
struct QuotaInfo;
}

namespace engagement {

std::string describe_points(const points::PointEntry& entry);
int net_reactions(const reactions::ReactionCount& count);
bool within_quota(const quota::QuotaInfo& info);
int point_level(unsigned int balance);

}  // namespace engagement
}  // namespace board

#endif
