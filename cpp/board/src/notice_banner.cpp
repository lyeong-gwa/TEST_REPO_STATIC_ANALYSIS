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