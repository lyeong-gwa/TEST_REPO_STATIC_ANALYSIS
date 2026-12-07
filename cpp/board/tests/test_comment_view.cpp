#include <string>

#include "board/comment_view.h"
#include "test_framework.h"

TEST(view_comment_line) {
    board::Comment comment;
    comment.id = 4;
    comment.authorId = 2;
    comment.body = "감사합니다";
    CHECK_EQ(board::view::comment_line(comment, 40), std::string("#4 회원 2: 감사합니다"));
}
