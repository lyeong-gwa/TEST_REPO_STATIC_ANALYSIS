#include "board/board_store.h"

#include <algorithm>
#include <ctime>

namespace board {

std::string now_text() {
    std::time_t now = std::time(nullptr);
    std::tm parts = {};
    gmtime_r(&now, &parts);
    char buffer[32] = {0};
    std::strftime(buffer, sizeof(buffer), "%Y-%m-%dT%H:%M:%SZ", &parts);
    return std::string(buffer);
}

const char* status_label(PostStatus status) {
    const char* label = "unknown";
    // [GoodCode][CTL-03] default 로 정의되지 않은 값도 처리
    switch (status) {
        case POST_DRAFT:
            label = "draft";
            break;
        case POST_PUBLISHED:
            label = "published";
            break;
        case POST_HIDDEN:
            label = "hidden";
            break;
        case POST_DELETED:
            label = "deleted";
            break;
        default:
            label = "unknown";
            break;
    }
    return label;
}

BoardStore::BoardStore()
    : nextMemberId_(1),
      nextCategoryId_(1),
      nextPostId_(1),
      nextCommentId_(1),
      nextAttachmentId_(1) {}

long BoardStore::add_member(const Member& member) {
    Member stored = member;
    stored.id = nextMemberId_++;
    members_.push_back(stored);
    loginIndex_[stored.loginId] = stored.id;
    return stored.id;
}

const Member* BoardStore::find_member(long id) const {
    for (std::size_t i = 0; i < members_.size(); ++i) {
        if (members_[i].id == id) {
            return &members_[i];
        }
    }
    return nullptr;
}

const Member* BoardStore::find_member_by_login(const std::string& loginId) const {
    std::map<std::string, long>::const_iterator found = loginIndex_.find(loginId);
    if (found == loginIndex_.end()) {
        return nullptr;
    }
    return find_member(found->second);
}

std::vector<Member> BoardStore::members() const {
    return members_;
}

bool BoardStore::update_role(long memberId, MemberRole role) {
    for (std::size_t i = 0; i < members_.size(); ++i) {
        if (members_[i].id == memberId) {
            members_[i].role = role;
            return true;
        }
    }
    return false;
}

long BoardStore::add_category(const std::string& name, int sortOrder) {
    Category category;
    category.id = nextCategoryId_++;
    category.name = name;
    category.sortOrder = sortOrder;
    categories_.push_back(category);
    return category.id;
}

const Category* BoardStore::find_category(long id) const {
    for (std::size_t i = 0; i < categories_.size(); ++i) {
        if (categories_[i].id == id) {
            return &categories_[i];
        }
    }
    return nullptr;
}

std::vector<Category> BoardStore::categories() const {
    return categories_;
}

long BoardStore::add_post(const Post& post) {
    Post stored = post;
    stored.id = nextPostId_++;
    if (stored.createdAt.empty()) {
        stored.createdAt = now_text();
    }
    posts_.push_back(stored);
    return stored.id;
}

Post* BoardStore::find_post(long id) {
    for (std::size_t i = 0; i < posts_.size(); ++i) {
        if (posts_[i].id == id) {
            return &posts_[i];
        }
    }
    return nullptr;
}

const Post* BoardStore::find_post(long id) const {
    for (std::size_t i = 0; i < posts_.size(); ++i) {
        if (posts_[i].id == id) {
            return &posts_[i];
        }
    }
    return nullptr;
}

std::vector<Post> BoardStore::list_posts(long categoryId, const PageRequest& page) const {
    std::vector<Post> visible;
    // 최신 글이 먼저 오도록 뒤에서부터 모은다.
    std::vector<Post>::const_reverse_iterator it = posts_.rbegin();
    // [GoodCode][COL-13] iterator 는 != 로만 비교
    for (; it != posts_.rend(); ++it) {
        if (it->status != POST_PUBLISHED) {
            continue;
        }
        if (categoryId != 0 && it->categoryId != categoryId) {
            continue;
        }
        visible.push_back(*it);
    }
    std::vector<Post> result;
    std::size_t first = static_cast<std::size_t>(page.page - 1) * static_cast<std::size_t>(page.size);
    for (std::size_t i = first; i < visible.size() && result.size() < static_cast<std::size_t>(page.size); ++i) {
        result.push_back(visible[i]);
    }
    return result;
}

std::size_t BoardStore::count_posts(long categoryId) const {
    std::size_t count = 0;
    for (std::size_t i = 0; i < posts_.size(); ++i) {
        if (posts_[i].status == POST_PUBLISHED && (categoryId == 0 || posts_[i].categoryId == categoryId)) {
            ++count;
        }
    }
    return count;
}

std::vector<Post> BoardStore::all_posts() const {
    return posts_;
}

PageRequest BoardStore::page_of_post(long postId, int pageSize) const {
    // [BadCode][OOP-18] 구조체를 초기화하지 않고 선언 (못 찾으면 page 가 쓰레기 값)
    PageRequest located;
    located.size = pageSize > 0 ? pageSize : 20;
    std::size_t index = 0;
    for (std::size_t i = 0; i < posts_.size(); ++i) {
        if (posts_[i].status != POST_PUBLISHED) {
            continue;
        }
        if (posts_[i].id == postId) {
            located.page = static_cast<int>(index / static_cast<std::size_t>(located.size)) + 1;
            break;
        }
        ++index;
    }
    return located;
}

long BoardStore::add_comment(const Comment& comment) {
    Comment stored = comment;
    stored.id = nextCommentId_++;
    if (stored.createdAt.empty()) {
        stored.createdAt = now_text();
    }
    comments_.push_back(stored);
    return stored.id;
}

std::vector<Comment> BoardStore::comments_of(long postId) const {
    std::vector<Comment> result;
    for (std::size_t i = 0; i < comments_.size(); ++i) {
        if (comments_[i].postId == postId) {
            result.push_back(comments_[i]);
        }
    }
    return result;
}

std::size_t BoardStore::comment_count() const {
    return comments_.size();
}

bool BoardStore::remove_comments_of(long postId) {
    std::size_t before = comments_.size();
    std::vector<Comment> kept;
    for (std::size_t i = 0; i < comments_.size(); ++i) {
        if (comments_[i].postId != postId) {
            kept.push_back(comments_[i]);
        }
    }
    comments_.swap(kept);
    return comments_.size() != before;
}

long BoardStore::add_attachment(const Attachment& attachment) {
    Attachment stored = attachment;
    stored.id = nextAttachmentId_++;
    attachments_.push_back(stored);
    return stored.id;
}

std::vector<Attachment> BoardStore::attachments_of(long postId) const {
    std::vector<Attachment> result;
    for (std::size_t i = 0; i < attachments_.size(); ++i) {
        if (attachments_[i].postId == postId) {
            result.push_back(attachments_[i]);
        }
    }
    return result;
}

}  // namespace board
