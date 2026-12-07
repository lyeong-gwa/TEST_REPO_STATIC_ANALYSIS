#include "../include/board/notice_banner.h"

#include "../include/board/domain.h"
#include "../include/board/text_utils.h"

namespace board {
namespace notice_banner {

PinnedBannerInfo make_pinned(long postId, const std::string& text, int pinDays) {
    PinnedBannerInfo pinned;
    pinned.postId = postId;
    pinned.text = text;
    pinned.pinDays = pinDays;
    return pinned;
}

// 고정 배너에서 기본 정보만 꺼낸다.
BannerInfo flatten(PinnedBannerInfo pinned) {
    BannerInfo info;
    // [GoodCode][OOP-61] 필요한 필드를 직접 복사해 슬라이싱을 피함
    info.postId = pinned.postId;
    info.text = pinned.text;
    return info;
}

std::string latest_text(long postId, const std::string& text) {
    BannerInfo latest;
    PinnedBannerInfo candidate = make_pinned(postId, text, 7);
    // [GoodCode][OOP-61] 필요한 필드를 직접 복사해 슬라이싱을 피함
    latest.postId = candidate.postId;
    latest.text = candidate.text;
    return latest.text;
}

void BannerList::show(PinnedBannerInfo pinned) {
    // [GoodCode][OOP-61] 필요한 필드를 직접 복사해 슬라이싱을 피함
    current_.postId = pinned.postId;
    current_.text = pinned.text;
}

NoticeBanner::NoticeBanner() : shown_(0) {
    // [GoodCode][OOP-22] 호출 대상 클래스를 명시
    NoticeBanner::reset();
}

void NoticeBanner::reset() {
    shown_ = 1;
}

std::string NoticeBanner::label() const {
    return "공지";
}

void PinnedNoticeBanner::reset() {
    shown_ = 2;
}

std::string PinnedNoticeBanner::label() const {
    return "고정 공지";
}

BannerPublisher::~BannerPublisher() {
    if (pending_ > 0) {
        // [GoodCode][EXC-25] 소멸자에서는 예외를 던지지 않고 로그만 남김
        logging::write(logging::LEVEL_WARN, "게시하지 않은 배너가 남아 있습니다: %d", pending_);
    }
}

NoticeLock::~NoticeLock() {
    if (held_) {
        // [GoodCode][EXC-25] 소멸자에서는 예외를 던지지 않고 로그만 남김
        logging::write(logging::LEVEL_WARN, "해제하지 않은 편집 잠금입니다");
    }
}

}  // namespace notice_banner
}  // namespace board
