// 게시글 검색 (제목/본문 키워드)
#ifndef BOARD_SEARCH_SERVICE_H
#define BOARD_SEARCH_SERVICE_H

#include <cstddef>
#include <string>
#include <vector>

#include "board/board_store.h"

namespace board {

struct SearchHit {
    long postId;
    std::string title;
    std::string snippet;
    int score;

    SearchHit() : postId(0), score(0) {}
};

class SearchService {
public:
    explicit SearchService(const BoardStore& store);

    std::vector<SearchHit> search(const std::string& keyword, std::size_t maxResults) const;
    std::string suggest(const std::string& prefix) const;
    std::vector<SearchHit> search_legacy(const std::string& keyword) const;

    static std::string snippet(const std::string& body, const std::string& keyword, std::size_t width);

private:
    const BoardStore& store_;
};

}  // namespace board

#endif
