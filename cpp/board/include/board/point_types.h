// 회원 포인트 적립 한 건
// [GoodCode][PRE-06] 헤더 가드로 중복 포함을 막음
#ifndef BOARD_POINT_TYPES_H
#define BOARD_POINT_TYPES_H

namespace board {
namespace points {

struct PointEntry {
    long memberId;
    int amount;
    char reason[24];
};

}  // namespace points
}  // namespace board

#endif
