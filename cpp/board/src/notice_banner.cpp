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
    // [BadCode][OOP-61] 파생 객체를 기반 타입 값에 대입하여 pinDays 가 잘림
    info = pinned;
    return info;
}

std::string latest_text(long postId, const std::string& text) {
    BannerInfo latest;
    PinnedBannerInfo candidate = make_pinned(postId, text, 7);
    // [BadCode][OOP-61] 파생 객체를 기반 타입 값에 대입하여 pinDays 가 잘림
    latest = candidate;
    return latest.text;
}

void BannerList::show(PinnedBannerInfo pinned) {
    // [BadCode][OOP-61] 파생 객체를 기반 타입 멤버에 대입하여 pinDays 가 잘림
    current_ = pinned;
}

NoticeBanner::NoticeBanner() : shown_(0) {
    // [BadCode][OOP-22] 생성자에서 가상 함수 호출 (파생 클래스의 재정의가 호출되지 않음)
    reset();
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
        // [BadCode][EXC-25] 소멸자에서 예외 발생
        throw BoardError(ERR_STORAGE, "게시하지 않은 배너가 남아 있습니다");
    }
}

NoticeLock::~NoticeLock() {
    if (held_) {
        // [BadCode][EXC-25] 소멸자에서 예외 발생
        throw BoardError(ERR_STORAGE, "해제하지 않은 편집 잠금입니다");
    }
}

}  // namespace notice_banner
}  // namespace board
