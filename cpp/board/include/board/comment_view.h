// 댓글 목록 한 줄 표시
// [GoodCode][PRE-05] 헤더마다 고유한 가드 매크로 이름 사용
#ifndef BOARD_COMMENT_VIEW_H
#define BOARD_COMMENT_VIEW_H

#include <cstddef>
#include <string>

#include "domain.h"

namespace board {
namespace view {

std::string comment_line(const Comment& comment, std::size_t bodyMax);

}  // namespace view
}  // namespace board

#endif
