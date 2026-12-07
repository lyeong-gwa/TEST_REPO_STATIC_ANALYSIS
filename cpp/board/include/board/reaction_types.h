// 게시글 반응(좋아요/싫어요) 집계
// [GoodCode][PRE-06] 헤더 가드로 중복 포함을 막음
#ifndef BOARD_REACTION_TYPES_H
#define BOARD_REACTION_TYPES_H

namespace board {
namespace reactions {

struct ReactionCount {
    long postId;
    int likes;
    int dislikes;
};

}  // namespace reactions
}  // namespace board

#endif
