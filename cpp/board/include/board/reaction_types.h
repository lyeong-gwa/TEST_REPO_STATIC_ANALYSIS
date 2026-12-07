// 게시글 반응(좋아요/싫어요) 집계
// [BadCode][PRE-06] 여러 파일에서 포함하는 헤더에 헤더 가드가 없음
namespace board {
namespace reactions {

struct ReactionCount {
    long postId;
    int likes;
    int dislikes;
};

}  // namespace reactions
}  // namespace board
