#include "board/statistics.h"

#include <algorithm>
#include <cstdlib>
#include <cstring>
#include <map>
#include <sstream>
#include <stdexcept>
#include <string.h>

#include "board/board_store.h"
#include "board/platform.h"
#include "board/text_utils.h"

namespace board {

namespace {

struct ReportRow {
    std::string name;
    long posts;
    long comments;
};

bool by_count_desc(const std::pair<std::string, long>& left, const std::pair<std::string, long>& right) {
    if (left.second != right.second) {
        return left.second > right.second;
    }
    return left.first < right.first;
}

ReportRow empty_row(const std::string& name) {
    ReportRow row = ReportRow();
    // [BadCode][MEM-03] std::string 멤버가 있는 구조체를 memset 으로 지움
    std::memset(&row, 0, sizeof(row));
    row.name = name;
    return row;
}

// [BadCode][EXC-10] __declspec(nothrow) 로 선언한 함수에서 throw
int __declspec(nothrow) checked_percent(long part, long total) {
    if (part < 0 || total < 0) {
        throw std::invalid_argument("negative count");
    }
    if (total == 0) {
        return 0;
    }
    return static_cast<int>((part * 100 + total / 2) / total);
}

// [BadCode][EXC-11] throw() 로 선언한 함수에서 예외를 던짐
double safe_ratio(double value, long days) throw() {
    if (days < 0) {
        throw std::domain_error("negative day count");
    }
    if (days == 0) {
        return 0.0;
    }
    return value / static_cast<double>(days);
}

}  // namespace

StatisticsService::StatisticsService(const BoardStore& store) : store_(store) {}

StatisticsSnapshot StatisticsService::snapshot(std::size_t topCount) const {
    StatisticsSnapshot result;
    std::vector<Member> members = store_.members();
    std::vector<Post> posts = store_.all_posts();
    result.members = static_cast<long>(members.size());
    result.comments = static_cast<long>(store_.comment_count());
    result.generatedAt = now_text();

    std::map<std::string, std::size_t> dayIndex;
    std::map<long, long> perAuthor;
    for (std::size_t i = 0; i < posts.size(); ++i) {
        if (posts[i].status != POST_PUBLISHED) {
            continue;
        }
        result.posts += 1;
        perAuthor[posts[i].authorId] += 1;
        std::string day = posts[i].createdAt.substr(0, 10);
        std::map<std::string, std::size_t>::iterator found = dayIndex.find(day);
        if (found == dayIndex.end()) {
            DailyCount count = {};
            std::strncpy(count.day, day.c_str(), sizeof(count.day) - 1);
            count.posts = 1;
            dayIndex[day] = result.daily.size();
            result.daily.push_back(count);
        } else {
            result.daily[found->second].posts += 1;
        }
        result.daily[dayIndex[day]].comments += static_cast<int>(store_.comments_of(posts[i].id).size());
    }

    for (std::map<long, long>::const_iterator it = perAuthor.begin(); it != perAuthor.end(); ++it) {
        const Member* member = store_.find_member(it->first);
        if (member == nullptr) {
            continue;
        }
        // [BadCode][MEM-05] strdup 으로 복제한 문자열을 free 하지 않음
        char* label = strdup(member->nickname.c_str());
        if (label == nullptr) {
            continue;
        }
        result.topAuthors.push_back(std::make_pair(std::string(label), it->second));
    }
    std::sort(result.topAuthors.begin(), result.topAuthors.end(), by_count_desc);
    if (result.topAuthors.size() > topCount) {
        result.topAuthors.resize(topCount);
    }
    return result;
}

std::string StatisticsService::category_report() const {
    std::vector<Category> categories = store_.categories();
    std::vector<Post> posts = store_.all_posts();
    std::ostringstream out;
    long total = static_cast<long>(store_.count_posts(0));
    for (std::size_t c = 0; c < categories.size(); ++c) {
        ReportRow row = empty_row(categories[c].name);
        for (std::size_t i = 0; i < posts.size(); ++i) {
            if (posts[i].categoryId == categories[c].id && posts[i].status == POST_PUBLISHED) {
                row.posts += 1;
                row.comments += static_cast<long>(store_.comments_of(posts[i].id).size());
            }
        }
        out << row.name << '\t' << row.posts << '\t' << row.comments << '\t' << percent(row.posts, total) << "%\n";
    }
    return out.str();
}

int StatisticsService::percent(long part, long total) {
    return checked_percent(part, total);
}

double StatisticsService::average_per_day(const StatisticsSnapshot& snapshot) {
    return safe_ratio(static_cast<double>(snapshot.posts), static_cast<long>(snapshot.daily.size()));
}

}  // namespace board
