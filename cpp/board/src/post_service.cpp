#include "board/post_service.h"

#include <cstdlib>
#include <cstring>

#include "board/text_utils.h"

namespace {
const std::size_t kTitleMax = 100;
const std::size_t kBodyMax = 4000;
const std::size_t kCommentMax = 500;
const int kDefaultPageSize = 20;
const int kMaxPageSize = 100;
}  // namespace

// [BadCode][PRE-01] 코드(익명 namespace) 뒤에 #include
#include <new>

namespace board {

PostService::PostService(BoardStore& store, const MemberService& members) : store_(store), members_(members) {}

long PostService::create(long authorId, long categoryId, const std::string& title, const std::string& body) {
    if (store_.find_member(authorId) == nullptr) {
        throw BoardError(ERR_FORBIDDEN, "로그인이 필요합니다.");
    }
    if (store_.find_category(categoryId) == nullptr) {
        throw BoardError(ERR_NOT_FOUND, "카테고리를 찾을 수 없습니다.");
    }
    std::string cleanTitle = text::trim(title);
    if (cleanTitle.empty()) {
        throw BoardError(ERR_INVALID_INPUT, "제목을 입력하세요.");
    }
    std::string problem = text::check_length("title", cleanTitle, kTitleMax);
    if (problem.empty()) {
        problem = text::check_length("body", body, kBodyMax);
    }
    if (!problem.empty()) {
        throw BoardError(ERR_INVALID_INPUT, problem);
    }
    Post post;
    post.authorId = authorId;
    post.categoryId = categoryId;
    post.title = cleanTitle;
    post.body = body;
    post.status = POST_PUBLISHED;
    long id = store_.add_post(post);
    logging::write(logging::LEVEL_INFO, "post created id=%ld author=%ld", id, authorId);
    return id;
}

void PostService::update(long memberId, long postId, const std::string& title, const std::string& body) {
    const Post& current = require_post(postId);
    check_owner(memberId, current);
    std::string cleanTitle = text::trim(title);
    if (cleanTitle.empty()) {
        throw BoardError(ERR_INVALID_INPUT, "제목을 입력하세요.");
    }
    Post* stored = store_.find_post(postId);
    stored->title = cleanTitle;
    stored->body = body;
}

void PostService::remove(long memberId, long postId) {
    const Post& current = require_post(postId);
    check_owner(memberId, current);
    Post* stored = store_.find_post(postId);
    stored->status = POST_DELETED;
    store_.remove_comments_of(postId);
    logging::write(logging::LEVEL_INFO, "post deleted id=%ld by=%ld", postId, memberId);
}

Post PostService::view(long postId) {
    require_post(postId);
    Post* stored = store_.find_post(postId);
    stored->viewCount += 1;
    return *stored;
}

std::vector<Post> PostService::list(long categoryId, int page, int size) const {
    // [BadCode][OOP-17] 이름 없는 임시 객체 생성 - 생성 즉시 소멸해 측정이 되지 않는다
    logging::ScopedTimer("post.list");
    PageRequest request = {page < 1 ? 1 : page, size < 1 ? kDefaultPageSize : size};
    if (request.size > kMaxPageSize) {
        request.size = kMaxPageSize;
    }
    return store_.list_posts(categoryId, request);
}

long PostService::add_comment(long memberId, long postId, const std::string& body) {
    const Post& post = require_post(postId);
    if (store_.find_member(memberId) == nullptr) {
        throw BoardError(ERR_FORBIDDEN, "로그인이 필요합니다.");
    }
    std::string clean = text::trim(body);
    if (clean.empty()) {
        throw BoardError(ERR_INVALID_INPUT, "댓글 내용을 입력하세요.");
    }
    std::string problem = text::check_length("comment", clean, kCommentMax);
    if (!problem.empty()) {
        throw BoardError(ERR_INVALID_INPUT, problem);
    }
    Comment comment;
    comment.postId = post.id;
    comment.authorId = memberId;
    comment.body = clean;
    return store_.add_comment(comment);
}

std::vector<Comment> PostService::comments(long postId) const {
    require_post(postId);
    return store_.comments_of(postId);
}

std::size_t PostService::import_comments(long postId, long authorId, const std::vector<std::string>& bodies) {
    require_post(postId);
    if (bodies.empty()) {
        return 0;
    }
    // [BadCode][MEM-04] 생성자가 있는 클래스(Comment)를 malloc 으로 할당 - 생성자가 호출되지 않는다
    Comment* batch = static_cast<Comment*>(std::malloc(bodies.size() * sizeof(Comment)));
    if (batch == nullptr) {
        throw BoardError(ERR_STORAGE, "메모리가 부족합니다.");
    }
    std::size_t imported = 0;
    for (std::size_t i = 0; i < bodies.size(); ++i) {
        std::string clean = text::trim(bodies[i]);
        if (clean.empty()) {
            continue;
        }
        batch[imported].postId = postId;
        batch[imported].authorId = authorId;
        batch[imported].body = clean;
        ++imported;
    }
    for (std::size_t i = 0; i < imported; ++i) {
        store_.add_comment(batch[i]);
    }
    std::free(batch);
    return imported;
}

PostDraft PostService::new_draft(long categoryId) const {
    PostDraft draft = PostDraft();
    // [BadCode][MEM-03] std::string 멤버가 있는 구조체를 memset 으로 초기화
    std::memset(&draft, 0, sizeof(draft));
    draft.categoryId = categoryId;
    draft.title = "제목 없음";
    return draft;
}

std::vector<std::string> PostService::feed_titles(std::size_t maxCount) const {
    std::vector<Post> all = store_.all_posts();
    std::vector<std::string> titles;
    // [BadCode][COL-12] 반복 범위를 <= size() 로 계산 - 마지막에 범위 밖 접근
    for (std::size_t i = 0; i <= all.size(); ++i) {
        if (titles.size() >= maxCount) {
            break;
        }
        if (all[i].status == POST_PUBLISHED) {
            titles.push_back(text::abbreviate(all[i].title, 60));
        }
    }
    return titles;
}

PageRequest PostService::parse_page(const std::string& query) {
    // [BadCode][OOP-18] 구조체를 초기화하지 않고 선언 - 쿼리에 없는 항목은 쓰레기 값으로 남는다
    PageRequest request;
    std::vector<std::string> pairs = text::split(query, '&');
    for (std::size_t i = 0; i < pairs.size(); ++i) {
        std::string::size_type eq = pairs[i].find('=');
        if (eq == std::string::npos) {
            continue;
        }
        std::string key = pairs[i].substr(0, eq);
        long value = 0;
        if (!text::parse_positive_long(pairs[i].substr(eq + 1), &value)) {
            continue;
        }
        if (key == "page") {
            request.page = static_cast<int>(value);
        } else if (key == "size") {
            request.size = static_cast<int>(value > kMaxPageSize ? kMaxPageSize : value);
        }
    }
    if (request.page < 1) {
        request.page = 1;
    }
    return request;
}

const Post& PostService::require_post(long postId) const {
    const Post* post = store_.find_post(postId);
    if (post == nullptr || post->status == POST_DELETED) {
        throw BoardError(ERR_NOT_FOUND, "게시글을 찾을 수 없습니다.");
    }
    return *post;
}

void PostService::check_owner(long memberId, const Post& post) const {
    if (post.authorId != memberId && !members_.is_admin(memberId)) {
        throw BoardError(ERR_FORBIDDEN, "작성자 또는 관리자만 할 수 있습니다.");
    }
}

}  // namespace board
