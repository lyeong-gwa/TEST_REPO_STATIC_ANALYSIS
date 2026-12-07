// 회원 첨부 용량 정보
// [BadCode][PRE-06] 여러 파일에서 포함하는 헤더에 헤더 가드가 없음
namespace board {
namespace quota {

struct QuotaInfo {
    long memberId;
    long limitBytes;
    long usedBytes;
};

}  // namespace quota
}  // namespace board
