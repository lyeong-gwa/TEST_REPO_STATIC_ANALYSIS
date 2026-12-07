#include "../include/board/post_view.h"

#include <sstream>

#include "../include/board/text_utils.h"

namespace board {
namespace view {

std::string post_line(const Post& post, std::size_t titleMax) {
    std::ostringstream out;
    out << '[' << post.id << "] " << text::abbreviate(post.title, titleMax) << " (조회 " << post.viewCount << ')';
    return out.str();
}

}  // namespace view
}  // namespace board
