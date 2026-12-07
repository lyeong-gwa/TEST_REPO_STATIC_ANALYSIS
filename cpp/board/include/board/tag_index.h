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

std::string describe_tag(const TagEntry& entry);
std::string tag_link(const TagEntry& entry);

class TagIndex {
public:
    void add(const std::string& name);
    int count_of(const std::string& name) const;

    // [GoodCode][OOP-59] const 를 매개변수 목록 뒤로 이동
    int tag_count() const { return static_cast<int>(counts_.size()); }
    // [GoodCode][OOP-59] const 를 매개변수 목록 뒤로 이동
    bool has_tag(const std::string& name) const { return counts_.find(name) != counts_.end(); }

private:
    std::map<std::string, int> counts_;
};

}  // namespace tags
}  // namespace board

#endif
