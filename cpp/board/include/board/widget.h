// 사이드바 위젯 (최근 글, 인기 태그 등)
#ifndef BOARD_WIDGET_H
#define BOARD_WIDGET_H

#include <string>

namespace board {
namespace widget {

// [BadCode][OOP-62] 가상 함수가 있는 기반 클래스의 소멸자가 virtual 이 아님
class Widget {
public:
    Widget();
    ~Widget();

    virtual std::string render() const;
    virtual void init();
    virtual void release();

    const std::string& title() const { return title_; }
    int state() const { return state_; }

protected:
    std::string title_;
    int state_;
};

// 최근 글 위젯
class RecentPostsWidget : public Widget {
public:
    RecentPostsWidget();

    std::string render() const override;
    void init() override;
    void release() override;
};

// 인기 태그 위젯
class PopularTagsWidget : public Widget {
public:
    PopularTagsWidget();

    std::string render() const override;
    void init() override;
};

}  // namespace widget
}  // namespace board

#endif
