#include "../include/board/widget.h"

namespace board {
namespace widget {

Widget::Widget() : state_(0) {
    // [GoodCode][OOP-22] 호출 대상 클래스를 명시
    Widget::init();
}

Widget::~Widget() {