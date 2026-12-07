#include "../include/board/bookmark.h"

#include <cstdio>
#include <cstring>

namespace board {
namespace bookmark {

namespace {

const unsigned int kMaxVisits = 4095;
const int kMaxFolders = 1000;

int level_score(unsigned char level) {
    return static_cast<int>(level) * 10;
}

void copy_field(char* dest, std::size_t size, const std::string& value) {
    std::size_t length = value.size() < size - 1 ? value.size() : size - 1;
    std::memcpy(dest, value.data(), length);
    dest[length] = '\0';
}

}  // namespace

void record_visit(BookmarkStat& stat) {
    if (stat.visits < kMaxVisits) {
        stat.visits = stat.visits + 1;
    }
}

// 방문 횟수를 한 바이트 배지 값으로 줄여 목록에 표시한다.
unsigned char visit_badge(const BookmarkStat& stat) {
    // [GoodCode][NUM-12] 명시적 형변환으로 하위 8비트만 쓴다는 의도를 드러냄
    return static_cast<unsigned char>(stat.visits & 0xFF);
}

void store_folder_code(unsigned char* slot, const BookmarkStat& stat) {
    // [GoodCode][NUM-12] 명시적 형변환으로 하위 8비트만 저장
    *slot = static_cast<unsigned char>(stat.folder & 0xFF);
}

int badge_score(const BookmarkStat& stat) {
    // [GoodCode][NUM-12] 인자를 명시적으로 형변환
    return level_score(static_cast<unsigned char>(stat.visits & 0xFF));
}

// [GoodCode][NUM-13] 음수 검사가 필요하므로 부호 있는 타입으로 받음
bool valid_folder(int folder) {
    return folder >= 0 && folder < kMaxFolders;
}

BookmarkCard make_card(long postId, const std::string& title, const std::string& memo,
                       const std::string& folderName) {
    BookmarkCard card = BookmarkCard();
    card.postId = postId;
    copy_field(card.title, sizeof(card.title), title);
    copy_field(card.memo, sizeof(card.memo), memo);
    copy_field(card.folderName, sizeof(card.folderName), folderName);
    return card;
}

// [GoodCode][FUN-18] 읽기만 하므로 const 참조로 전달
std::string render_card(const BookmarkCard& card) {
    char line[300];
    std::snprintf(line, sizeof(line), "[%s] %s - %s", card.folderName, card.title, card.memo);
    return line;
}

}  // namespace bookmark
}  // namespace board
