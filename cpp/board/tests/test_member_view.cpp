#include <string>

#include "board/member_view.h"
#include "test_framework.h"

TEST(view_member_line) {
    board::Member member;
    member.nickname = "홍길동";
    member.loginId = "hong";
    CHECK_EQ(board::view::member_line(member), std::string("홍길동 (hong)"));
}
