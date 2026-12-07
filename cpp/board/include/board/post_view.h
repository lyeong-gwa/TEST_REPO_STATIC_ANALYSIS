// 게시글 목록 한 줄 표시
// [GoodCode][PRE-05] 헤더마다 고유한 가드 매크로 이름 사용
#ifndef BOARD_POST_VIEW_H
#define BOARD_POST_VIEW_H

#include <cstddef>
#include <string>

#include "domain.h"

namespace board {
namespace view {

std::string post_line(const Post& post, std::size_t titleMax);

}  // namespace view
}  // namespace board

#endif
