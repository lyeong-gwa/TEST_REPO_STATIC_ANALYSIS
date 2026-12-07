#include "../include/board/engagement.h"

#include "../include/board/point_types.h"
#include "../include/board/quota_types.h"
#include "../include/board/reaction_types.h"

namespace board {
namespace engagement {

std::string describe_points(const points::PointEntry& entry) {
    return std::string(entry.reason) + " " + (entry.amount >= 0 ? "+" : "") + std::to_string(entry.amount);
}

int net_reactions(const reactions::ReactionCount& count) {
    return count.likes - count.dislikes;
}

bool within_quota(const quota::QuotaInfo& info) {
    return info.usedBytes <= info.limitBytes;
}

// 포인트 100점마다 한 단계
// [GoodCode][NUM-13] 음수 잔액을 검사할 수 있도록 부호 있는 타입으로 받음
int point_level(int balance) {
    if (balance >= 0) {
        return static_cast<int>(balance / 100);
    }
    return 0;
}

}  // namespace engagement
}  // namespace board
