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
    // [BadCode][NUM-12] 12비트 비트필드를 8비트 반환형으로 암시적 축소
    return stat.visits;
}

void store_folder_code(unsigned char* slot, const BookmarkStat& stat) {
    // [BadCode][NUM-12] 10비트 비트필드를 8비트 슬롯에 암시적 축소 대입
    *slot = stat.folder;
}

int badge_score(const BookmarkStat& stat) {
    // [BadCode][NUM-12] 12비트 비트필드를 unsigned char 인자로 암시적 축소 전달
    return level_score(stat.visits);
}

bool valid_folder(unsigned int folder) {
    // [BadCode][NUM-13] 부호 없는 값은 항상 0 이상이라 비교가 항상 참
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

// [BadCode][FUN-18] 250바이트가 넘는 카드 구조체를 값으로 전달
std::string render_card(BookmarkCard card) {
    char line[300];
    std::snprintf(line, sizeof(line), "[%s] %s - %s", card.folderName, card.title, card.memo);
    return line;
}

}  // namespace bookmark
}  // namespace board
