// 게시글과 댓글
#ifndef BOARD_POST_SERVICE_H
#define BOARD_POST_SERVICE_H

#include <cstddef>
#include <string>
#include <vector>

#include "board/board_store.h"
#include "board/domain.h"
#include "board/member_service.h"

namespace board {

// 작성 중인 글 (임시 저장)
struct PostDraft {
    long categoryId;
    std::string title;
    std::string body;
    bool notice;
};

class PostService {
public:
    PostService(BoardStore& store, const MemberService& members);

    long create(long authorId, long categoryId, const std::string& title, const std::string& body);
    void update(long memberId, long postId, const std::string& title, const std::string& body);
    void remove(long memberId, long postId);
    Post view(long postId);
    std::vector<Post> list(long categoryId, int page, int size) const;

    long add_comment(long memberId, long postId, const std::string& body);
    std::vector<Comment> comments(long postId) const;
    std::size_t import_comments(long postId, long authorId, const std::vector<std::string>& bodies);

    PostDraft new_draft(long categoryId) const;
    std::vector<std::string> feed_titles(std::size_t maxCount) const;
    static PageRequest parse_page(const std::string& query);

private:
    const Post& require_post(long postId) const;
    void check_owner(long memberId, const Post& post) const;

    BoardStore& store_;
    const MemberService& members_;
};

}  // namespace board

#endif
