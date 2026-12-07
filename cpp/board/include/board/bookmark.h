// 게시글 즐겨찾기: 회원별 북마크 카드와 열람 통계 요약
#ifndef BOARD_BOOKMARK_H
#define BOARD_BOOKMARK_H

#include <string>

namespace board {
namespace bookmark {

// 즐겨찾기 한 건의 열람 통계. 목록이 길어서 비트필드로 묶어 둔다.
struct BookmarkStat {
    unsigned int visits : 12;
    unsigned int folder : 10;
    unsigned int pinned : 1;

    BookmarkStat() : visits(0), folder(0), pinned(0) {}
};

// 목록 화면에 그리는 카드 한 장
struct BookmarkCard {
    char title[80];
    char memo[120];
    char folderName[32];
    long postId;
    BookmarkStat stat;
};

void record_visit(BookmarkStat& stat);
unsigned char visit_badge(const BookmarkStat& stat);
void store_folder_code(unsigned char* slot, const BookmarkStat& stat);
int badge_score(const BookmarkStat& stat);
bool valid_folder(unsigned int folder);
BookmarkCard make_card(long postId, const std::string& title, const std::string& memo,
                       const std::string& folderName);
std::string render_card(BookmarkCard card);

}  // namespace bookmark
}  // namespace board

#endif
