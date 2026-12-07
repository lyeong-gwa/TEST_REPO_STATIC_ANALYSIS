// 게시글 목록 한 줄 표시
// [BadCode][PRE-05] 다른 화면 헤더와 같은 가드 매크로 이름(BOARD_VIEW_H)을 사용
#ifndef BOARD_VIEW_H
#define BOARD_VIEW_H

#include <cstddef>
#include <string>

#include "domain.h"

namespace board {
namespace view {

std::string post_line(const Post& post, std::size_t titleMax);

}  // namespace view
}  // namespace board

#endif
