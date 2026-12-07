// 회원 첨부 용량 정보
// [GoodCode][PRE-06] 헤더 가드로 중복 포함을 막음
#ifndef BOARD_QUOTA_TYPES_H
#define BOARD_QUOTA_TYPES_H

namespace board {
namespace quota {

struct QuotaInfo {
    long memberId;
    long limitBytes;
    long usedBytes;
};

}  // namespace quota
}  // namespace board

#endif
