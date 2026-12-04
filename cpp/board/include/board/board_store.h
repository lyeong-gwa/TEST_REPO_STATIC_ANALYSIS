// 메모리 저장소 (회원, 카테고리, 게시글, 댓글, 첨부 메타데이터)
#ifndef BOARD_BOARD_STORE_H
#define BOARD_BOARD_STORE_H

#include <cstddef>
#include <map>
#include <string>
#include <vector>

#include "board/domain.h"

namespace board {

std::string now_text();
const char* status_label(PostStatus status);

class BoardStore {
public:
    BoardStore();

    long add_member(const Member& member);
    const Member* find_member(long id) const;
    const Member* find_member_by_login(const std::string& loginId) const;
    std::vector<Member> members() const;
    bool update_role(long memberId, MemberRole role);

    long add_category(const std::string& name, int sortOrder);
    const Category* find_category(long id) const;
    std::vector<Category> categories() const;

    long add_post(const Post& post);
    Post* find_post(long id);
    const Post* find_post(long id) const;
    std::vector<Post> list_posts(long categoryId, const PageRequest& page) const;
    std::size_t count_posts(long categoryId) const;
    std::vector<Post> all_posts() const;
    PageRequest page_of_post(long postId, int pageSize) const;

    long add_comment(const Comment& comment);
    std::vector<Comment> comments_of(long postId) const;
    std::size_t comment_count() const;
    bool remove_comments_of(long postId);

    long add_attachment(const Attachment& attachment);
    std::vector<Attachment> attachments_of(long postId) const;

private:
    long nextMemberId_;
    long nextCategoryId_;
    long nextPostId_;
    long nextCommentId_;
    long nextAttachmentId_;
    std::vector<Member> members_;
    std::vector<Category> categories_;
    std::vector<Post> posts_;
    std::vector<Comment> comments_;
    std::vector<Attachment> attachments_;
    std::map<std::string, long> loginIndex_;
};

}  // namespace board

#endif
