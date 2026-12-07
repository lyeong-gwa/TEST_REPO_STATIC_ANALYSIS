// 게시글 CSV 가져오기/내보내기 (이전 시스템 연동)
#ifndef BOARD_IMPORT_EXPORT_H
#define BOARD_IMPORT_EXPORT_H

#include <cstddef>
#include <string>
#include <vector>

#include "domain.h"

namespace board {
namespace transfer {

struct CsvRow {
    std::string title;
    std::string author;
    int views;

    CsvRow() : views(0) {}
};

struct ImportStats {
    int rows;
    int skipped;
    int bytes;
};

bool parse_csv_line(const std::string& line, CsvRow* row);
std::vector<CsvRow> parse_csv(const std::string& text);
std::string export_csv(const std::vector<CsvRow>& rows);
ImportStats summarize(const std::vector<CsvRow>& rows);
bool validate_rows(const std::vector<CsvRow>& rows);
const char* column_name(int column);
int checked_column(int column) throw(BoardError);

// 목록/식별자 도우미
long* grow_ids(long* ids, std::size_t count);
bool contains_row_id(const std::vector<long>& ids, long id);
std::string digit_suffix(int digit);
std::string normalize_name(const char* raw);
std::size_t pending_count(std::size_t rows);

// 가변 인자 로그 도우미
void note_stats(std::string& out, const char* fmt, ...);
std::string legacy_note(const char* fmt, ...);
std::string doubled_note(const char* fmt, ...);
std::string row_error(const std::string& pattern, ...);

// 구 시스템 연동 (관리 CLI 전용)
int count_long_titles(const std::vector<CsvRow>& rows, std::size_t limit);
int open_filter_pipe();
std::string numbered_line(int number, const char* prefix);
long parse_hex_id(const char* text);
void clear_row_buffer(char* buffer, std::size_t length);
void trace_import(const std::string& name);
std::string joined_titles(const std::vector<CsvRow>& rows);
void reset_row(CsvRow* row);
std::size_t remember_category(const std::string& name);
std::string read_back(const char* path);
bool stamp_file(const char* path, const std::string& header);
bool append_note(const char* path, const std::string& note);
int weighted_total(std::size_t count);

}  // namespace transfer
}  // namespace board

#endif
