#include "../include/board/widget.h"

namespace board {
namespace widget {

Widget::Widget() : state_(0) {
    // [GoodCode][OOP-22] 호출 대상 클래스를 명시
    Widget::init();
}

Widget::~Widget() {
    // [GoodCode][OOP-22] 호출 대상 클래스를 명시
    Widget::release();
}

std::string Widget::render() const {
    return "<div>" + title_ + "</div>";
}

void Widget::init() {
    title_ = "위젯";
    state_ = 1;
}

void Widget::release() {
    state_ = 0;
}

RecentPostsWidget::RecentPostsWidget() {
    init();
}

std::string RecentPostsWidget::render() const {
    return "<ul class=\"recent\">" + title_ + "</ul>";
}

void RecentPostsWidget::init() {
    title_ = "최근 글";
    state_ = 2;
}

void RecentPostsWidget::release() {
    state_ = -1;
}

PopularTagsWidget::PopularTagsWidget() {
    init();
}

std::string PopularTagsWidget::render() const {
    return "<p class=\"tags\">" + title_ + "</p>";
}

void PopularTagsWidget::init() {
    title_ = "인기 태그";
    state_ = 3;
}

}  // namespace widget
}  // namespace board
