// 공지 배너: 상단 고정 공지와 게시 잠금
#ifndef BOARD_NOTICE_BANNER_H
#define BOARD_NOTICE_BANNER_H

#include <string>

namespace board {
namespace notice_banner {

// 배너 기본 정보
struct BannerInfo {
    long postId;
    std::string text;

    BannerInfo() : postId(0) {}
};

// 상단 고정 배너: 기본 정보에 고정 일수를 더한다.
struct PinnedBannerInfo : public BannerInfo {
    int pinDays;

    PinnedBannerInfo() : pinDays(0) {}
};

PinnedBannerInfo make_pinned(long postId, const std::string& text, int pinDays);
BannerInfo flatten(PinnedBannerInfo pinned);
std::string latest_text(long postId, const std::string& text);

// 현재 표시 중인 배너 보관
class BannerList {
public:
    void show(PinnedBannerInfo pinned);
    const BannerInfo& current() const { return current_; }

private:
    BannerInfo current_;
};

// 공지 배너 (화면 표시 규칙)
// [BadCode][OOP-62] 가상 함수가 있는 기반 클래스의 소멸자가 virtual 이 아님
class NoticeBanner {
public:
    NoticeBanner();
    ~NoticeBanner() {}

    virtual void reset();
    virtual std::string label() const;

    int shown() const { return shown_; }

protected:
    int shown_;
};

class PinnedNoticeBanner : public NoticeBanner {
public:
    void reset() override;
    std::string label() const override;
};

// 게시 대기 건수를 확인하는 발행기. 모두 처리한 뒤 소멸해야 한다.
class BannerPublisher {
public:
    BannerPublisher() : pending_(0) {}
    ~BannerPublisher();

    void queue() { ++pending_; }
    void publish_all() { pending_ = 0; }
    int pending() const { return pending_; }

private:
    int pending_;
};

// 배너 편집 잠금. 해제한 뒤 소멸해야 한다.
class NoticeLock {
public:
    NoticeLock() : held_(true) {}
    ~NoticeLock();

    void release() { held_ = false; }
    bool held() const { return held_; }

private:
    bool held_;
};

}  // namespace notice_banner
}  // namespace board

#endif
