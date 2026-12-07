#include <string>

#include "board/post_view.h"
#include "test_framework.h"

TEST(view_post_line) {
    board::Post post;
    post.id = 7;
    post.title = "안내";
    post.viewCount = 3;
    CHECK_EQ(board::view::post_line(post, 40), std::string("[7] 안내 (조회 3)"));
}
