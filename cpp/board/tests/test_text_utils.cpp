#include <string>
#include <vector>

#include "board/text_utils.h"
#include "test_framework.h"

using board::text::abbreviate;
using board::text::contains_ignore_case;
using board::text::escape_html;
using board::text::highlight;
using board::text::join;
using board::text::parse_positive_long;
using board::text::split;
using board::text::to_lower_ascii;
using board::text::trim;

TEST(text_trim_removes_outer_whitespace) {
    CHECK_EQ(trim("  hello \t\n"), std::string("hello"));
    CHECK_EQ(trim("   "), std::string());
    CHECK_EQ(trim("a b"), std::string("a b"));
}

TEST(text_lower_ascii_keeps_korean) {
    CHECK_EQ(to_lower_ascii("Board 게시판 ABC"), std::string("board 게시판 abc"));
}

TEST(text_split_skips_empty_parts) {
    std::vector<std::string> parts = split(" c++ , ,java,python ", ',');
    CHECK_EQ(parts.size(), 3u);
    CHECK_EQ(parts[0], std::string("c++"));
    CHECK_EQ(parts[2], std::string("python"));
}

TEST(text_join_with_delimiter) {
    std::vector<std::string> parts;
    parts.push_back("a");
    parts.push_back("b");
    parts.push_back("c");
    CHECK_EQ(join(parts, ", "), std::string("a, b, c"));
    CHECK_EQ(join(std::vector<std::string>(), ","), std::string());
}

TEST(text_escape_html) {
    CHECK_EQ(escape_html("<b>\"x\" & y</b>"), std::string("&lt;b&gt;&quot;x&quot; &amp; y&lt;/b&gt;"));
}

TEST(text_abbreviate_keeps_utf8_boundary) {
    CHECK_EQ(abbreviate("short", 10), std::string("short"));
    CHECK_EQ(abbreviate("abcdefghij", 6), std::string("abc..."));
    std::string cut = abbreviate("가나다라마바", 8);
    CHECK_EQ(cut, std::string("가..."));
}

TEST(text_contains_ignore_case) {
    CHECK(contains_ignore_case("Hello Board", "board"));
    CHECK(!contains_ignore_case("Hello", "bye"));
    CHECK(contains_ignore_case("anything", ""));
}

TEST(text_highlight_escapes_and_marks) {
    CHECK_EQ(highlight("C++ <Build> build", "build"),
             std::string("C++ &lt;<mark>Build</mark>&gt; <mark>build</mark>"));
}

TEST(text_parse_positive_long) {
    long value = 0;
    CHECK(parse_positive_long(" 42 ", &value));
    CHECK_EQ(value, 42L);
    CHECK(!parse_positive_long("abc", &value));
    CHECK(!parse_positive_long("-5", &value));
    CHECK(!parse_positive_long("0", &value));
}

TEST(text_check_length_accepts_short_values) {
    CHECK_EQ(board::text::check_length("title", "짧은 제목", 100), std::string());
}

TEST(logging_format_and_level_filter) {
    CHECK_EQ(board::logging::format("%s-%03d", "post", 7), std::string("post-007"));
    std::vector<std::string> sink;
    board::logging::set_sink(&sink);
    board::logging::write(board::logging::LEVEL_DEBUG, "hidden %d", 1);
    board::logging::write(board::logging::LEVEL_WARN, "shown %d", 2);
    static std::vector<std::string> discard;
    board::logging::set_sink(&discard);
    CHECK_EQ(sink.size(), 1u);
    CHECK_EQ(sink[0], std::string("WARN shown 2"));
}
