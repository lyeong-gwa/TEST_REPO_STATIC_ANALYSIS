#include "../include/board/tag_index.h"

#include <cstring>

namespace board {
namespace tags {

namespace {

void copy_text(char* dest, std::size_t size, const std::string& value) {
    std::size_t length = value.size() < size - 1 ? value.size() : size - 1;
    std::memcpy(dest, value.data(), length);
    dest[length] = '\0';
}

}  // namespace

TagEntry make_entry(const std::string& name, const std::string& description, int usage) {
    TagEntry entry = TagEntry();
    copy_text(entry.name, sizeof(entry.name), name);
    copy_text(entry.description, sizeof(entry.description), description);
    entry.usage = usage;
    return entry;
}

// [GoodCode][FUN-18] 읽기만 하므로 const 참조로 전달
std::string describe_tag(const TagEntry& entry) {
    return std::string(entry.name) + " (" + std::to_string(entry.usage) + ")";
}

// [GoodCode][FUN-18] 읽기만 하므로 const 참조로 전달
std::string tag_link(const TagEntry& entry) {
    return "/tags/" + std::string(entry.name);
}

void TagIndex::add(const std::string& name) {
    ++counts_[name];
}

int TagIndex::count_of(const std::string& name) const {
    std::map<std::string, int>::const_iterator found = counts_.find(name);
    return found == counts_.end() ? 0 : found->second;
}

}  // namespace tags
}  // namespace board
