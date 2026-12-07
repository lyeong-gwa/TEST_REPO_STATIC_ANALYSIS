// 회원 포인트 적립 한 건
// [BadCode][PRE-06] 여러 파일에서 포함하는 헤더에 헤더 가드가 없음
namespace board {
namespace points {

struct PointEntry {
    long memberId;
    int amount;
    char reason[24];
};

}  // namespace points
}  // namespace board
