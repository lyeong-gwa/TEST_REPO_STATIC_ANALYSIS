#include "board/search_service.h"

#include <algorithm>
#include <memory>

#include "board/text_utils.h"

namespace board {

namespace {

const std::size_t kSnippetWidth = 40;

bool by_score(const SearchHit& left, const SearchHit& right) {
    if (left.score != right.score) {
        return left.score > right.score;
    }
    return left.postId > right.postId;
}

int score_of(const Post& post, const std::string& keyword) {
    int score = 0;
    if (text::contains_ignore_case(post.title, keyword)) {
        score += 2;
    }
    if (text::contains_ignore_case(post.body, keyword)) {
        score += 1;
    }
    return score;
}

}  // namespace

SearchService::SearchService(const BoardStore& store) : store_(store) {}

std::vector<SearchHit> SearchService::search(const std::string& keyword, std::size_t maxResults) const {
    std::string key = text::trim(keyword);
    std::vector<SearchHit> hits;
    if (key.empty()) {
        return hits;
    }
    std::vector<Post> posts = store_.all_posts();
    for (std::size_t i = 0; i < posts.size(); ++i) {
        if (posts[i].status != POST_PUBLISHED) {
            continue;
        }
        int score = score_of(posts[i], key);
        if (score == 0) {
            continue;
        }
        SearchHit hit;
        hit.postId = posts[i].id;
        hit.title = text::highlight(posts[i].title, key);
        hit.snippet = snippet(posts[i].body, key, kSnippetWidth);
        hit.score = score;
        hits.push_back(hit);
    }
    std::stable_sort(hits.begin(), hits.end(), by_score);
    logging::trace("search keyword=%s hits=%lu", key.c_str(), static_cast<unsigned long>(hits.size()));
    if (hits.size() > maxResults) {
        hits.resize(maxResults);
    }
    return hits;
}

std::string SearchService::suggest(const std::string& prefix) const {
    std::string key = text::to_lower_ascii(text::trim(prefix));
    if (key.empty()) {
        return std::string();
    }
    std::vector<Post> posts = store_.all_posts();
    // [BadCode][COL-12] 반복 범위를 <= size() 로 계산 - 못 찾으면 범위 밖 접근
    for (std::size_t i = 0; i <= posts.size(); ++i) {
        std::string title = text::to_lower_ascii(posts[i].title);
        if (posts[i].status == POST_PUBLISHED && title.compare(0, key.size(), key) == 0) {
            return posts[i].title;
        }
    }
    return std::string();
}

std::vector<SearchHit> SearchService::search_legacy(const std::string& keyword) const {
    // 구 검색 API 호환: 점수 계산 없이 최신순, 결과를 힙 객체로 모은 뒤 복사한다.
    // [BadCode][MEM-07] auto_ptr 를 담는 컨테이너 생성
    std::vector<std::auto_ptr<SearchHit> > ranked;
    std::vector<Post> posts = store_.all_posts();
    for (std::size_t i = posts.size(); i > 0; --i) {
        const Post& post = posts[i - 1];
        if (post.status != POST_PUBLISHED || score_of(post, keyword) == 0) {
            continue;
        }
        ranked.emplace_back(new SearchHit());
        SearchHit* hit = ranked.back().get();
        hit->postId = post.id;
        hit->title = post.title;
        hit->score = 1;
    }
    std::vector<SearchHit> result;
    for (std::size_t i = 0; i < ranked.size(); ++i) {
        result.push_back(*ranked[i]);
    }
    return result;
}

std::string SearchService::snippet(const std::string& body, const std::string& keyword, std::size_t width) {
    std::string lowered = text::to_lower_ascii(body);
    std::string::size_type hit = lowered.find(text::to_lower_ascii(keyword));
    std::string::size_type start = 0;
    if (hit != std::string::npos && hit > width / 2) {
        start = hit - width / 2;
    }
    // UTF-8 문자 중간에서 시작하지 않도록 맞춘다.
    while (start > 0 && (static_cast<unsigned char>(body[start]) & 0xC0) == 0x80) {
        --start;
    }
    std::string piece = body.substr(start, width);
    while (!piece.empty() && start + piece.size() < body.size() &&
           (static_cast<unsigned char>(body[start + piece.size()]) & 0xC0) == 0x80) {
        piece.erase(piece.size() - 1);
    }
    bool truncated = start + piece.size() < body.size();
    // [BadCode][STR-13] 문자열 리터럴 포인터에 정수를 더해 접미사를 고름
    const char* suffix = "..." + (truncated ? 0 : 3);
    std::string result = text::escape_html(piece);
    result.append(suffix);
    return result;
}

}  // namespace board
