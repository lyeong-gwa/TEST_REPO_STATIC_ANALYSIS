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

// [GoodCode][OOP-60] 복사 생성자와 복사 대입 연산자를 함께 정의
RevisionLog::RevisionLog(const RevisionLog& other)
    : ids_(new int[other.capacity_]()), capacity_(other.capacity_), count_(other.count_) {
    for (int i = 0; i < count_; ++i) {
        ids_[i] = other.ids_[i];
    }
}

RevisionLog& RevisionLog::operator=(const RevisionLog& other) {
    if (this != &other) {
        int* copy = new int[other.capacity_]();
        for (int i = 0; i < other.count_; ++i) {
            copy[i] = other.ids_[i];
        }
        delete[] ids_;
        ids_ = copy;
        capacity_ = other.capacity_;
        count_ = other.count_;
    }
    return *this;
}

void RevisionLog::record(int id) {
    if (count_ < capacity_) {
        ids_[count_++] = id;
    }
}

AutosaveSlot::AutosaveSlot(int size) : stamps_(new long[size]()), size_(size) {}

AutosaveSlot::~AutosaveSlot() {
    delete[] stamps_;
}

// [GoodCode][OOP-60] 복사 생성자와 복사 대입 연산자를 함께 정의
AutosaveSlot::AutosaveSlot(const AutosaveSlot& other) : stamps_(new long[other.size_]()), size_(other.size_) {
    for (int i = 0; i < size_; ++i) {
        stamps_[i] = other.stamps_[i];
    }
}

AutosaveSlot& AutosaveSlot::operator=(const AutosaveSlot& other) {
    if (this != &other) {
        long* copy = new long[other.size_]();
        for (int i = 0; i < other.size_; ++i) {
            copy[i] = other.stamps_[i];
        }
        delete[] stamps_;
        stamps_ = copy;
        size_ = other.size_;
    }
    return *this;
}

void AutosaveSlot::set_stamp(int index, long stamp) {
    if (index < size_) {
        stamps_[index] = stamp;
    }
}

}  // namespace drafts
}  // namespace board
