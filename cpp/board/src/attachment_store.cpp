#include "board/attachment_store.h"

#include <sys/stat.h>
#include <sys/types.h>

#include <cstdio>
#include <cstdlib>
#include <cstring>
#include <fstream>
#include <memory>
#include <sstream>

#include "board/platform.h"
#include "board/text_utils.h"

namespace board {

namespace {
const std::size_t kChunkSize = 4096;
const std::size_t kPathMax = 512;
const char* const kIndexFile = "attachments.idx";
}  // namespace

AttachmentStore::AttachmentStore(BoardStore& store, const std::string& baseDir)
    : store_(store), baseDir_(baseDir), sequence_(0) {
    ::mkdir(baseDir_.c_str(), 0755);
}

Attachment AttachmentStore::save(long postId, const std::string& originalName, const std::string& data) {
    if (store_.find_post(postId) == nullptr) {
        throw BoardError(ERR_NOT_FOUND, "게시글을 찾을 수 없습니다.");
    }
    std::string clean = safe_name(originalName);
    if (clean.empty()) {
        throw BoardError(ERR_INVALID_INPUT, "파일 이름이 올바르지 않습니다.");
    }
    ++sequence_;
    std::ostringstream stored;
    stored << postId << '_' << sequence_ << '_' << clean;
    std::string path = path_of(stored.str());
    std::ofstream out(path.c_str(), std::ios::binary | std::ios::trunc);
    if (!out) {
        throw BoardError(ERR_STORAGE, "첨부파일을 저장할 수 없습니다.");
    }
    out.write(data.data(), static_cast<std::streamsize>(data.size()));
    out.close();
    if (!out) {
        throw BoardError(ERR_STORAGE, "첨부파일을 저장할 수 없습니다.");
    }
    Attachment attachment;
    attachment.postId = postId;
    attachment.originalName = clean;
    attachment.storedName = stored.str();
    attachment.size = static_cast<long>(data.size());
    attachment.id = store_.add_attachment(attachment);
    return attachment;
}

std::string AttachmentStore::load(const Attachment& attachment) const {
    std::ifstream in(path_of(attachment.storedName).c_str(), std::ios::binary);
    if (!in) {
        throw BoardError(ERR_NOT_FOUND, "첨부파일이 없습니다.");
    }
    std::ostringstream content;
    content << in.rdbuf();
    return content.str();
}

bool AttachmentStore::remove_file(const Attachment& attachment) const {
    return std::remove(path_of(attachment.storedName).c_str()) == 0;
}

std::string AttachmentStore::path_of(const std::string& storedName) const {
    std::string path(baseDir_);
    path.push_back(BOARD_PATH_SEP);
    path.append(storedName);
    return path;
}

std::string AttachmentStore::legacy_path(const std::string& storedName) const {
    char path[kPathMax] = {0};
    std::snprintf(path, sizeof(path), "%s", baseDir_.c_str());
    char full[kPathMax * 2] = {0};
    // [GoodCode][API-08] 출력 버퍼를 따로 두고 크기를 지정하는 snprintf 사용
    std::snprintf(full, sizeof(full), "%s/%s", path, storedName.c_str());
    return std::string(full);
}

unsigned long AttachmentStore::write_with_checksum(const std::string& storedName, const std::string& data) const {
    std::string path = legacy_path(storedName);
    std::FILE* fp = std::fopen(path.c_str(), "w+b");
    if (fp == nullptr) {
        return 0;
    }
    std::fseek(fp, 0, SEEK_SET);
    // [GoodCode][TYP-06] 개수 인자에 실제 길이를 넘김
    std::fwrite(data.data(), 1, data.size(), fp);
    std::fseek(fp, 0, SEEK_SET);
    char buffer[kChunkSize];
    unsigned long sum = 1;
    std::size_t got = 0;
    // [GoodCode][API-11] 읽기/쓰기 모드("w+b")로 열고 되감은 뒤 읽기
    while ((got = std::fread(buffer, 1, sizeof(buffer), fp)) > 0) {
        sum = adler32(buffer, got, sum);
    }
    std::fclose(fp);
    return sum;
}

bool AttachmentStore::rewrite_header(const std::string& storedName, const std::string& header) const {
    std::FILE* fp = std::fopen(legacy_path(storedName).c_str(), "r+b");
    if (fp == nullptr) {
        return false;
    }
    char existing[16] = {0};
    std::fseek(fp, 0, SEEK_SET);
    std::size_t got = std::fread(existing, 1, sizeof(existing) - 1, fp);
    bool hasMagic = got >= 4 && std::strncmp(existing, "BRD1", 4) == 0;
    // [GoodCode][API-12] 쓰기 전에 fseek 로 위치를 다시 지정
    std::fseek(fp, 0, SEEK_SET);
    std::fwrite(header.data(), 1, header.size(), fp);
    std::fclose(fp);
    return hasMagic;
}

bool AttachmentStore::append_index(const std::string& storedName, long size) const {
    std::string indexPath = legacy_path(kIndexFile);
    std::FILE* fp = std::fopen(indexPath.c_str(), "a");
    if (fp == nullptr) {
        return false;
    }
    std::fseek(fp, 0, SEEK_END);
    // [GoodCode][API-13] 추가 모드("a")로 연 파일에 쓰기
    int written = std::fprintf(fp, "%s\t%ld\n", storedName.c_str(), size);
    std::fclose(fp);
    return written > 0;
}

unsigned long AttachmentStore::checksum_file(const std::string& storedName) const {
    std::ifstream in(path_of(storedName).c_str(), std::ios::binary);
    if (!in) {
        return 0;
    }
    // [BadCode][MEM-06] auto_ptr 로 배열(new[])을 관리 - delete[] 가 아닌 delete 로 해제된다
    std::auto_ptr<char> buffer(new char[kChunkSize]);
    unsigned long sum = 1;
    while (in) {
        in.read(buffer.get(), static_cast<std::streamsize>(kChunkSize));
        std::streamsize got = in.gcount();
        if (got <= 0) {
            break;
        }
        sum = adler32(buffer.get(), static_cast<std::size_t>(got), sum);
    }
    return sum;
}

std::string AttachmentStore::read_chunk(const std::string& storedName, long offset, std::size_t size) const {
    std::ifstream in(path_of(storedName).c_str(), std::ios::binary);
    if (!in || size == 0) {
        return std::string();
    }
    in.seekg(offset, std::ios::beg);
    char* chunk = new char[size];
    in.read(chunk, static_cast<std::streamsize>(size));
    std::string result(chunk, static_cast<std::size_t>(in.gcount()));
    // [BadCode][MEM-02] new[] 로 할당한 메모리를 free 로 해제
    std::free(chunk);
    return result;
}

std::vector<long> AttachmentStore::chunk_offsets(long totalSize, long chunkSize) {
    std::vector<long> result;
    if (totalSize <= 0 || chunkSize <= 0) {
        return result;
    }
    std::size_t count = static_cast<std::size_t>((totalSize + chunkSize - 1) / chunkSize);
    // [BadCode][MEM-01] calloc 크기 인자에 sizeof 대신 숫자 8 을 직접 사용
    long* offsets = static_cast<long*>(std::calloc(count, 8));
    if (offsets == nullptr) {
        return result;
    }
    for (std::size_t i = 0; i < count; ++i) {
        offsets[i] = static_cast<long>(i) * chunkSize;
    }
    result.assign(offsets, offsets + count);
    std::free(offsets);
    return result;
}

std::string AttachmentStore::safe_name(const std::string& originalName) {
    std::string name = text::trim(originalName);
    std::string::size_type slash = name.find_last_of("/\\");
    if (slash != std::string::npos) {
        name = name.substr(slash + 1);
    }
    std::string clean;
    for (std::size_t i = 0; i < name.size(); ++i) {
        unsigned char c = static_cast<unsigned char>(name[i]);
        if (c < 0x20 || c == ':' || c == '*' || c == '?' || c == '"' || c == '<' || c == '>' || c == '|') {
            clean.push_back('_');
        } else {
            clean.push_back(name[i]);
        }
    }
    if (clean == "." || clean == "..") {
        return std::string();
    }
    return clean;
}

unsigned long AttachmentStore::adler32(const char* data, std::size_t size, unsigned long seed) {
    const unsigned long kMod = 65521UL;
    unsigned long a = seed & 0xFFFFUL;
    unsigned long b = (seed >> 16) & 0xFFFFUL;
    for (std::size_t i = 0; i < size; ++i) {
        a = (a + static_cast<unsigned char>(data[i])) % kMod;
        b = (b + a) % kMod;
    }
    return (b << 16) | a;
}

}  // namespace board
