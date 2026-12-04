// 첨부파일 저장소 (로컬 디스크)
#ifndef BOARD_ATTACHMENT_STORE_H
#define BOARD_ATTACHMENT_STORE_H

#include <cstddef>
#include <string>
#include <vector>

#include "board/board_store.h"
#include "board/domain.h"

namespace board {

class AttachmentStore {
public:
    AttachmentStore(BoardStore& store, const std::string& baseDir);

    Attachment save(long postId, const std::string& originalName, const std::string& data);
    std::string load(const Attachment& attachment) const;
    bool remove_file(const Attachment& attachment) const;
    std::string path_of(const std::string& storedName) const;

    // 구 파일 서버 호환 기능 (관리 CLI 에서만 사용)
    unsigned long write_with_checksum(const std::string& storedName, const std::string& data) const;
    bool rewrite_header(const std::string& storedName, const std::string& header) const;
    bool append_index(const std::string& storedName, long size) const;
    unsigned long checksum_file(const std::string& storedName) const;
    std::string read_chunk(const std::string& storedName, long offset, std::size_t size) const;

    static std::vector<long> chunk_offsets(long totalSize, long chunkSize);
    static std::string safe_name(const std::string& originalName);
    static unsigned long adler32(const char* data, std::size_t size, unsigned long seed);

private:
    std::string legacy_path(const std::string& storedName) const;

    BoardStore& store_;
    std::string baseDir_;
    long sequence_;
};

}  // namespace board

#endif
