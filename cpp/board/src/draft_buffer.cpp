#include "../include/board/draft_buffer.h"

namespace board {
namespace drafts {

DraftBuffer::DraftBuffer(int capacity) : data_(new char[capacity]), capacity_(capacity) {
    for (int i = 0; i < capacity_; ++i) {
        data_[i] = '\0';
    }
}

DraftBuffer::~DraftBuffer() {
    delete[] data_;
}

// [GoodCode][OOP-60] 복사 생성자와 복사 대입 연산자를 함께 정의
DraftBuffer::DraftBuffer(const DraftBuffer& other) : data_(new char[other.capacity_]), capacity_(other.capacity_) {
    for (int i = 0; i < capacity_; ++i) {
        data_[i] = other.data_[i];
    }
}

DraftBuffer& DraftBuffer::operator=(const DraftBuffer& other) {
    if (this != &other) {
        char* copy = new char[other.capacity_];
        for (int i = 0; i < other.capacity_; ++i) {
            copy[i] = other.data_[i];
        }
        delete[] data_;
        data_ = copy;
        capacity_ = other.capacity_;
    }
    return *this;
}

void DraftBuffer::write(const char* text) {
    int i = 0;
    for (; i < capacity_ - 1 && text[i] != '\0'; ++i) {
        data_[i] = text[i];
    }
    for (; i < capacity_; ++i) {
        data_[i] = '\0';
    }
}

RevisionLog::RevisionLog(int capacity) : ids_(new int[capacity]()), capacity_(capacity), count_(0) {}

RevisionLog::~RevisionLog() {
    delete[] ids_;
}
