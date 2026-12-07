#include "../include/board/comment_view.h"

#include <sstream>

#include "../include/board/text_utils.h"

namespace board {
namespace view {

std::string comment_line(const Comment& comment, std::size_t bodyMax) {
    std::ostringstream out;
    out << '#' << comment.id << " 회원 " << comment.authorId << ": " << text::abbreviate(comment.body, bodyMax);
    return out.str();
}

}  // namespace view
}  // namespace board
