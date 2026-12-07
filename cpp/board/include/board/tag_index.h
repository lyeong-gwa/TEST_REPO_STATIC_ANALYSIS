// 게시글 태그 색인과 태그 카드
#ifndef BOARD_TAG_INDEX_H
#define BOARD_TAG_INDEX_H

#include <map>
#include <string>

namespace board {
namespace tags {

// 태그 한 건: 이름, 설명, 사용 횟수
struct TagEntry {
    char name[48];
    char description[96];
    int usage;
};

TagEntry make_entry(const std::string& name, const std::string& description, int usage);

std::string describe_tag(TagEntry entry);
std::string tag_link(TagEntry entry);

class TagIndex {
public:
    void add(const std::string& name);
    int count_of(const std::string& name) const;

    // [BadCode][OOP-59] 값 반환형의 const 는 효과가 없다
    const int tag_count() { return static_cast<int>(counts_.size()); }
    // [BadCode][OOP-59] 값 반환형의 const 는 효과가 없다
    const bool has_tag(const std::string& name) { return counts_.find(name) != counts_.end(); }

private:
    std::map<std::string, int> counts_;
};

}  // namespace tags
}  // namespace board

#endif
