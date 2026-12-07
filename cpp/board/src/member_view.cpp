#include "../include/board/member_view.h"

#include <sstream>

namespace board {
namespace view {

std::string member_line(const Member& member) {
    std::ostringstream out;
    out << member.nickname << " (" << member.loginId << ')' << (member.active ? "" : " [비활성]");
    return out.str();
}

}  // namespace view
}  // namespace board
