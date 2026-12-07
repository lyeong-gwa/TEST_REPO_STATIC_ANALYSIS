#include "../include/board/attachment_cache.h"

namespace board {
namespace attachment_cache {

namespace {

struct SlotInfo {
    int memberId;
    int used;
};

struct UploadInfo {
    int length;
    int parts;
};

}  // namespace

int content_checksum(const char* data, int size) {
    if (size <= 0) {
        return 0;
    }
    char* copy = new char[size];
    for (int i = 0; i < size; ++i) {
        copy[i] = data[i];
    }
    int sum = 0;
    for (int i = 0; i < size; ++i) {
        sum += static_cast<unsigned char>(copy[i]);
    }
    // [GoodCode][MEM-02] new[] 에 맞춰 delete[] 로 해제
    delete[] copy;
    return sum;
}

int thumbnail_header_length(const char* original, int width) {
    if (width <= 0) {
        return 0;
    }
    char* line = new char[96];
    int length = 0;
    while (original[length] != '\0' && length < 90) {
        line[length] = original[length];
        ++length;
    }
    line[length] = '@';
    int total = length + 1 + width % 10;
    // [GoodCode][MEM-02] new[] 에 맞춰 delete[] 로 해제
    delete[] line;
    return total;
}

int count_zero_bytes(const char* data, int size) {
    if (size <= 0) {
        return 0;
    }
    int* histogram = new int[256]();
    for (int i = 0; i < size; ++i) {
        ++histogram[static_cast<unsigned char>(data[i])];
    }
    int zeros = histogram[0];
    // [GoodCode][MEM-02] new[] 에 맞춰 delete[] 로 해제
    delete[] histogram;
    return zeros;
}

int reserve_slot(int memberId) {
    if (memberId <= 0) {
        return -1;
    }
    SlotInfo* slot = new SlotInfo();
    slot->memberId = memberId;
    slot->used = 1;
    int used = slot->used;
    // [GoodCode][MEM-02] new 에 맞춰 delete 로 해제
    delete slot;
    return used;
}

int upload_parts(int nameLength) {
    if (nameLength <= 0) {
        return 0;
    }
    UploadInfo* info = new UploadInfo();
    info->length = nameLength;
    info->parts = nameLength / 64 + 1;
    int parts = info->parts;
    // [GoodCode][MEM-02] new 에 맞춰 delete 로 해제
    delete info;
    return parts;
}

long quota_left(long limit, long used) {
    if (limit <= 0) {
        return 0;
    }
    long* left = new long(limit - used);
    long result = *left;
    // [GoodCode][MEM-02] new 에 맞춰 delete 로 해제
    delete left;
    return result;
}

ThumbnailBuffer::ThumbnailBuffer(int size) : size_(size), pixels_(0) {
    // [GoodCode][RES-09] 생성자에서 할당한 버퍼 (소멸자에서 delete[] 로 해제)
    pixels_ = new char[size];
    clear();
}

ThumbnailBuffer::~ThumbnailBuffer() {
    delete[] pixels_;
}

void ThumbnailBuffer::clear() {
    for (int i = 0; i < size_; ++i) {
        pixels_[i] = '\0';
    }
}

void ThumbnailBuffer::set(int index, char value) {
    if (index >= 0 && index < size_) {
        pixels_[index] = value;
    }
}

char ThumbnailBuffer::get(int index) const {
    return index >= 0 && index < size_ ? pixels_[index] : '\0';
}

UploadSession::UploadSession() : progress_(0) {
    // [GoodCode][RES-09] 생성자에서 할당한 진행 상태 (소멸자에서 delete 로 해제)
    progress_ = new Progress();
}

UploadSession::~UploadSession() {
    delete progress_;
}

void UploadSession::advance(int delta) {
    progress_->percent += delta;
    if (progress_->percent > 100) {
        progress_->percent = 100;
    }
}

int UploadSession::percent() const {
    return progress_->percent;
}

PreviewCache::PreviewCache(int capacity) : capacity_(capacity), codes_(0) {
    // [GoodCode][RES-09] 생성자에서 할당한 번호 배열 (소멸자에서 delete[] 로 해제)
    codes_ = new int[capacity]();
}

PreviewCache::~PreviewCache() {
    delete[] codes_;
}

void PreviewCache::put(int index, int code) {
    if (index >= 0 && index < capacity_) {
        codes_[index] = code;
    }
}

int PreviewCache::get(int index) const {
    return index >= 0 && index < capacity_ ? codes_[index] : 0;
}

}  // namespace attachment_cache
}  // namespace board
