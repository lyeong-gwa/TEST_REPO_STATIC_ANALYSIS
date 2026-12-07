// 첨부파일 업로드 중간 처리: 체크섬, 썸네일 헤더, 슬롯 예약, 임시 버퍼
#ifndef BOARD_ATTACHMENT_CACHE_H
#define BOARD_ATTACHMENT_CACHE_H

namespace board {
namespace attachment_cache {

int content_checksum(const char* data, int size);
int thumbnail_header_length(const char* original, int width);
int count_zero_bytes(const char* data, int size);

int reserve_slot(int memberId);
int upload_parts(int nameLength);
long quota_left(long limit, long used);

// 썸네일 픽셀 버퍼
class ThumbnailBuffer {
public:
    explicit ThumbnailBuffer(int size);
    ~ThumbnailBuffer();

    void clear();
    int size() const { return size_; }
    void set(int index, char value);
    char get(int index) const;

private:
    ThumbnailBuffer(const ThumbnailBuffer&);
    ThumbnailBuffer& operator=(const ThumbnailBuffer&);

    int size_;
    char* pixels_;
};

// 업로드 진행 상태
class UploadSession {
public:
    UploadSession();
    ~UploadSession();

    void advance(int delta);
    int percent() const;

private:
    UploadSession(const UploadSession&);
    UploadSession& operator=(const UploadSession&);

    struct Progress {
        int percent;
    };
    Progress* progress_;
};

// 미리보기 번호 캐시
class PreviewCache {
public:
    explicit PreviewCache(int capacity);
    ~PreviewCache();

    void put(int index, int code);
    int get(int index) const;

private:
    PreviewCache(const PreviewCache&);
    PreviewCache& operator=(const PreviewCache&);

    int capacity_;
    int* codes_;
};

}  // namespace attachment_cache
}  // namespace board

#endif
