#include "board/text_utils.h"

#include <cctype>
#include <cerrno>
#include <cstdlib>
#include <sstream>
// [GoodCode][PRE-01] 모든 #include 를 파일 맨 앞에 모은다
#include <algorithm>

namespace {
const std::size_t kEllipsisLength = 3;
}  // namespace


namespace board {
namespace text {

std::string trim(const std::string& value) {
    std::string::size_type first = value.find_first_not_of(" \t\r\n");
    if (first == std::string::npos) {
        return std::string();
    }
    std::string::size_type last = value.find_last_not_of(" \t\r\n");
    return value.substr(first, last - first + 1);
}

std::string to_lower_ascii(const std::string& value) {
    std::string lowered(value);
    for (std::size_t i = 0; i < lowered.size(); ++i) {
        unsigned char c = static_cast<unsigned char>(lowered[i]);
        if (c < 0x80) {
            lowered[i] = static_cast<char>(std::tolower(c));
        }
    }
    return lowered;
}

std::vector<std::string> split(const std::string& value, char delimiter) {
    std::vector<std::string> parts;
    std::string current;
    std::istringstream input(value);
    while (std::getline(input, current, delimiter)) {
        std::string piece = trim(current);
        if (!piece.empty()) {
            parts.push_back(piece);
        }
    }
    return parts;
}

std::string join(const std::vector<std::string>& parts, const std::string& delimiter) {
    std::string joined;
    std::vector<std::string>::const_iterator it = parts.begin();
    // [GoodCode][COL-13] iterator 는 != 로만 비교
    while (it != parts.end()) {
        if (!joined.empty()) {
            joined.append(delimiter);
        }
        joined.append(*it);
        ++it;
    }
    return joined;
}

std::string escape_html(const std::string& value) {
    std::string escaped;
    escaped.reserve(value.size());
    for (std::size_t i = 0; i < value.size(); ++i) {
        char c = value[i];
        if (c == '<') {
            escaped.append("&lt;");
        } else if (c == '>') {
            escaped.append("&gt;");
        } else if (c == '&') {
            escaped.append("&amp;");
        } else if (c == '"') {
            escaped.append("&quot;");
        } else {
            escaped.push_back(c);
        }
    }
    return escaped;
}

std::string abbreviate(const std::string& value, std::size_t maxLength) {
    if (value.size() <= maxLength || maxLength <= kEllipsisLength) {
        return value;
    }
    std::string cut = value.substr(0, maxLength - kEllipsisLength);
    // UTF-8 다중 바이트 문자가 잘리지 않도록 이어지는 바이트를 걷어 낸다.
    while (!cut.empty() && (static_cast<unsigned char>(cut[cut.size() - 1]) & 0xC0) == 0x80) {
        cut.erase(cut.size() - 1);
    }
    if (!cut.empty() && (static_cast<unsigned char>(cut[cut.size() - 1]) & 0xC0) == 0xC0) {
        cut.erase(cut.size() - 1);
    }
    cut.append("...");
    return cut;
}

bool contains_ignore_case(const std::string& haystack, const std::string& needle) {
    if (needle.empty()) {
        return true;
    }
    std::string h = to_lower_ascii(haystack);
    std::string n = to_lower_ascii(needle);
    return std::search(h.begin(), h.end(), n.begin(), n.end()) != h.end();
}

std::string highlight(const std::string& text, const std::string& keyword) {
    std::string escaped = escape_html(text);
    if (keyword.empty()) {
        return escaped;
    }
    std::string key = escape_html(keyword);
    std::string lowered = to_lower_ascii(escaped);
    std::string lowKey = to_lower_ascii(key);
    std::string out;
    std::string::size_type from = 0;
    std::string::size_type hit = lowered.find(lowKey, from);
    while (hit != std::string::npos) {
        out.append(escaped, from, hit - from);
        out.append("<mark>");
        out.append(escaped, hit, key.size());
        out.append("</mark>");
        from = hit + key.size();
        hit = lowered.find(lowKey, from);
    }
    out.append(escaped, from, std::string::npos);
    return out;
}

bool parse_positive_long(const std::string& value, long* out) {
    std::string digits = trim(value);
    if (digits.empty() || digits.size() > 18) {
        return false;
    }
    for (std::size_t i = 0; i < digits.size(); ++i) {
        if (!std::isdigit(static_cast<unsigned char>(digits[i]))) {
            return false;
        }
    }
    errno = 0;
    char* end = nullptr;
    long parsed = std::strtol(digits.c_str(), &end, 10);
    if (errno != 0 || parsed <= 0) {
        return false;
    }
    *out = parsed;
    return true;
}

long decode_short_code(const std::string& code) {
    std::string cleaned = to_lower_ascii(trim(code));
    if (cleaned.empty()) {
        return 0;
    }
    errno = 0;
    char* end = nullptr;
    // [GoodCode][API-09] 단축 코드는 base36 이므로 진법 36 을 지정
    long decoded = std::strtol(cleaned.c_str(), &end, 36);
    if (errno != 0 || end == nullptr || *end != '\0' || decoded <= 0) {
        return 0;
    }
    return decoded;
}

std::string check_length(const std::string& field, const std::string& value, std::size_t maxLength) {
    if (value.size() <= maxLength) {
        return std::string();
    }
    // [GoodCode][STR-13] std::ostringstream 으로 문자열과 숫자를 잇는다
    std::ostringstream message;
    message << "최대 길이를 넘었습니다: " << maxLength;
    std::string result(field);
    result.append(" - ");
    result.append(message.str());
    return result;
}

}  // namespace text
}  // namespace board
