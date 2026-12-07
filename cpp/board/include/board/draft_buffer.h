// 글쓰기 임시저장: 본문 버퍼, 수정 이력, 자동저장 시각 목록
#ifndef BOARD_DRAFT_BUFFER_H
#define BOARD_DRAFT_BUFFER_H

namespace board {
namespace drafts {

// 작성 중인 본문을 힙에 보관한다.
class DraftBuffer {
public:
    explicit DraftBuffer(int capacity);
    ~DraftBuffer();
    DraftBuffer(const DraftBuffer& other);
    DraftBuffer& operator=(const DraftBuffer& other);

    void write(const char* text);
    const char* text() const { return data_; }

private:
    char* data_;
    int capacity_;
};

// 수정 이력의 리비전 번호를 보관한다.
class RevisionLog {
public:
    explicit RevisionLog(int capacity);
    ~RevisionLog();
    RevisionLog(const RevisionLog& other);
    RevisionLog& operator=(const RevisionLog& other);

    void record(int id);
    int count() const { return count_; }
    int at(int index) const { return index < count_ ? ids_[index] : 0; }

private:
    int* ids_;
    int capacity_;
    int count_;
};

// 자동저장 시각 목록
class AutosaveSlot {
public:
    explicit AutosaveSlot(int size);
    ~AutosaveSlot();
    AutosaveSlot(const AutosaveSlot& other);
    AutosaveSlot& operator=(const AutosaveSlot& other);

    void set_stamp(int index, long stamp);
    long stamp(int index) const { return index < size_ ? stamps_[index] : 0; }

private:
    long* stamps_;
    int size_;
};

}  // namespace drafts
}  // namespace board

#endif
