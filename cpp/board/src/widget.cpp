#include "../include/board/widget.h"

namespace board {
namespace widget {

Widget::Widget() : state_(0) {
    // [BadCode][OOP-22] 생성자에서 가상 함수 호출 (파생 클래스의 재정의가 호출되지 않음)
    init();
}

Widget::~Widget() {
    // [BadCode][OOP-22] 소멸자에서 가상 함수 호출 (파생 클래스의 재정의가 호출되지 않음)
    release();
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
