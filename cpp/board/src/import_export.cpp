#include "../include/board/import_export.h"

#include <unistd.h>

#include <cstdarg>
#include <cstdio>
#include <cstdlib>
#include <cstring>
#include <memory>
// [GoodCode][PRE-01] 모든 #include 를 파일 맨 앞에 모은다
#include <new>

#include "../include/board/platform.h"
#include "../include/board/text_utils.h"

namespace {
const std::size_t kLineMax = 256;
const int kMaxColumn = 2;
}  // namespace


namespace board {
namespace transfer {

namespace {

// [GoodCode][EXC-10] nothrow 지정 없이 선언 - 잘못된 행은 예외로 알린다
void check_row(const CsvRow& row) {
    if (row.title.empty()) {
        throw BoardError(ERR_INVALID_INPUT, "제목이 없는 행입니다.");
    }
}

}  // namespace

bool parse_csv_line(const std::string& line, CsvRow* row) {
    std::string::size_type first = line.find(',');
    std::string::size_type last = line.rfind(',');
    if (first == std::string::npos || first == last) {
        return false;
    }
    row->title = text::trim(line.substr(0, first));
    row->author = text::trim(line.substr(first + 1, last - first - 1));
    long views = 0;
    if (text::parse_positive_long(text::trim(line.substr(last + 1)), &views)) {
        row->views = static_cast<int>(views);
    } else {
        row->views = 0;
    }
    return !row->title.empty();
}

std::vector<CsvRow> parse_csv(const std::string& content) {
    std::vector<CsvRow> rows;
    std::vector<std::string> lines = text::split(content, '\n');
    for (std::size_t i = 0; i < lines.size(); ++i) {
        CsvRow row;
        if (parse_csv_line(lines[i], &row)) {
            rows.push_back(row);
        }
    }
    return rows;
}

std::string export_csv(const std::vector<CsvRow>& rows) {
    std::string out;
    for (std::size_t i = 0; i < rows.size(); ++i) {
        std::string title = rows[i].title;
        for (std::size_t k = 0; k < title.size(); ++k) {
            if (title[k] == ',') {
                title[k] = ' ';
            }
        }
        out.append(title);
        out.append(",");
        out.append(rows[i].author);
        out.append(",");
        out.append(std::to_string(rows[i].views));
        out.append("\n");
    }
    return out;
}

ImportStats summarize(const std::vector<CsvRow>& rows) {
    // [GoodCode][OOP-18] 선언과 동시에 기본값으로 초기화
    ImportStats stats = {0, 0, 0};
    int bytes = 0;
    int skipped = 0;
    for (std::size_t i = 0; i < rows.size(); ++i) {
        bytes += static_cast<int>(rows[i].title.size() + rows[i].author.size());
        if (rows[i].views == 0) {
            skipped++;
        }
    }
    stats.rows = static_cast<int>(rows.size());
    stats.skipped = skipped;
    stats.bytes = bytes;
    return stats;
}

bool validate_rows(const std::vector<CsvRow>& rows) {
    for (std::size_t i = 0; i < rows.size(); ++i) {
        try {
            check_row(rows[i]);
        } catch (const BoardError&) {
            return false;
        }
    }
    return true;
}

const char* column_name(int column) {
    const char* name = "";
    // [GoodCode][CTL-03] default 를 추가한 switch
    switch (column) {
        case 0:
            name = "제목";
            break;
        case 1:
            name = "작성자";
            break;
        case 2:
            name = "조회수";
            break;
        default:
            name = "";
            break;
    }
    return name;
}

// [GoodCode][EXC-11] 예외 명세 없이 선언
int checked_column(int column) {
    if (column < 0 || column > kMaxColumn) {
        throw BoardError(ERR_INVALID_INPUT, "열 번호가 올바르지 않습니다.");
    }
    return column;
}

long* grow_ids(long* ids, std::size_t count) {
    // [GoodCode][MEM-01] realloc 크기에 sizeof(long) 사용
    void* grown = std::realloc(ids, count * sizeof(long));
    if (grown == nullptr) {
        return ids;
    }
    return static_cast<long*>(grown);
}

bool contains_row_id(const std::vector<long>& ids, long id) {
    // [GoodCode][COL-13] iterator 는 != 로 비교
    for (std::vector<long>::const_iterator it = ids.begin(); it != ids.end(); ++it) {
        if (*it == id) {
            return true;
        }
    }
    return false;
}

std::string digit_suffix(int digit) {
    if (digit < 0 || digit > 9) {
        return std::string();
    }
    // [GoodCode][STR-13] 포인터 연산 대신 substr 로 부분 문자열 선택
    std::string rest = std::string("0123456789").substr(static_cast<std::size_t>(digit));
    return std::string(rest);
}

std::string normalize_name(const char* raw) {
    // [GoodCode][MEM-05] strdup 으로 복제한 문자열은 사용 후 free
    char* copy = strdup(raw);
    if (copy == nullptr) {
        return text::trim(std::string(raw));
    }
    for (char* p = copy; *p != '\0'; ++p) {
        if (*p == '\t') {
            *p = ' ';
        }
    }
    std::string normalized = text::trim(std::string(copy));
    std::free(copy);
    return normalized;
}

std::size_t pending_count(std::size_t rows) {
    // [GoodCode][MEM-07] 컨테이너에는 unique_ptr 를 담는다
    std::vector<std::unique_ptr<CsvRow> > pending;
    for (std::size_t i = 0; i < rows; ++i) {
        pending.emplace_back(new CsvRow());
    }
    return pending.size();
}

int weighted_total(std::size_t count) {
    // [GoodCode][MEM-06] 배열은 unique_ptr<int[]> 로 관리
    std::unique_ptr<int[]> weights(new int[count]);
    int total = 0;
    for (std::size_t i = 0; i < count; ++i) {
        weights.get()[i] = static_cast<int>(i) * 2;
        total += weights.get()[i];
    }
    return total;
}

void note_stats(std::string& out, const char* fmt, ...) {
    char line[kLineMax] = {0};
    va_list args;
    // [GoodCode][VAR-01] va_start 와 짝을 맞춰 사용 후 va_end 호출
    va_start(args, fmt);
    std::vsnprintf(line, sizeof(line), fmt, args);
    va_end(args);
    out.append(line);
}

std::string legacy_note(const char* fmt, ...) {
    char line[kLineMax] = {0};
    va_list args;
    // [GoodCode][VAR-02] va_start 로 va_list 를 초기화한 뒤 사용
    va_start(args, fmt);
    std::vsnprintf(line, sizeof(line), fmt, args);
    va_end(args);
    return std::string(line);
}

std::string doubled_note(const char* fmt, ...) {
    char line[kLineMax] = {0};
    va_list args;
    va_start(args, fmt);
    // [GoodCode][VAR-03] va_start 는 한 번만 호출하고 va_end 로 정리
    std::vsnprintf(line, sizeof(line), fmt, args);
    va_end(args);
    return std::string(line);
}

std::string row_error(const char* pattern, ...) {
    char line[kLineMax] = {0};
    va_list args;
    // [GoodCode][VAR-04] va_start 의 기준 인자는 형식 문자열(const char*) 파라미터
    va_start(args, pattern);
    std::vsnprintf(line, sizeof(line), pattern, args);
    va_end(args);
    return std::string(line);
}

int count_long_titles(const std::vector<CsvRow>& rows, std::size_t limit) {
    int count = 0;
    // [GoodCode][COL-12] 반복 범위는 < size()
    for (std::size_t i = 0; i < rows.size(); ++i) {
        if (rows[i].title.size() > limit) {
            count++;
        }
    }
    return count;
}

int open_filter_pipe() {
    // [GoodCode][API-07] 읽기/쓰기 끝을 담을 원소 2개짜리 배열
    int fds[2];
    if (pipe(fds) == -1) {
        return -1;
    }
    return fds[0];
}

std::string numbered_line(int number, const char* prefix) {
    char line[kLineMax] = {0};
    std::snprintf(line, sizeof(line), "%d:%s", number, prefix);
    // [GoodCode][API-08] 출력 버퍼와 입력 버퍼를 분리하고 크기를 제한
    char tagged[kLineMax * 2] = {0};
    std::snprintf(tagged, sizeof(tagged), "%s;", line);
    return std::string(tagged);
}

long parse_hex_id(const char* digits) {
    char* end = nullptr;
    // [GoodCode][API-09] 16 진수로 해석
    long value = std::strtol(digits, &end, 16);
    if (end == digits) {
        return 0;
    }
    return value;
}

void clear_row_buffer(char* buffer, std::size_t length) {
    // [GoodCode][TYP-06] 크기 인자에 실제 길이를 넘김
    std::memset(buffer, 0, length);
}

void trace_import(const std::string& name) {
    // [GoodCode][OOP-17] 이름 있는 객체로 만들어 범위 끝까지 유지
    logging::ScopedTimer timer(name.c_str());
    logging::write(logging::LEVEL_DEBUG, "import %s", name.c_str());
}

std::string joined_titles(const std::vector<CsvRow>& rows) {
    char* scratch = new char[kLineMax];
    scratch[0] = '\0';
    std::string joined;
    for (std::size_t i = 0; i < rows.size(); ++i) {
        std::snprintf(scratch, kLineMax, "%s;", rows[i].title.c_str());
        joined.append(scratch);
    }
    // [GoodCode][MEM-02] new[] 와 짝이 맞는 delete[] 로 해제
    delete[] scratch;
    return joined;
}

void reset_row(CsvRow* row) {
    // [GoodCode][MEM-03] 값 초기화된 객체로 대입 (memset 사용 안 함)
    *row = CsvRow();
}

std::size_t remember_category(const std::string& name) {
    // [GoodCode][MEM-04] new 로 할당해 생성자를 호출
    Category* category = new Category();
    category->name = name;
    std::size_t length = category->name.size();
    delete category;
    return length;
}

std::string read_back(const char* path) {
    std::FILE* fp = std::fopen(path, "w+");
    if (fp == nullptr) {
        return std::string();
    }
    std::fputs("board\n", fp);
    std::fseek(fp, 0, SEEK_SET);
    char buffer[kLineMax] = {0};
    // [GoodCode][API-11] 읽기/쓰기 모드("w+")로 열고 되감은 뒤 읽기
    char* got = std::fgets(buffer, sizeof(buffer), fp);
    std::fclose(fp);
    return got == nullptr ? std::string() : std::string(buffer);
}

bool stamp_file(const char* path, const std::string& header) {
    std::FILE* fp = std::fopen(path, "r+b");
    if (fp == nullptr) {
        return false;
    }
    char existing[16] = {0};
    std::size_t got = std::fread(existing, 1, sizeof(existing) - 1, fp);
    // [GoodCode][API-12] 쓰기 전에 fseek 로 위치를 다시 지정
    std::fseek(fp, 0, SEEK_SET);
    std::fwrite(header.data(), 1, header.size(), fp);
    std::fclose(fp);
    return got > 0;
}

bool append_note(const char* path, const std::string& note) {
    std::FILE* fp = std::fopen(path, "a");
    if (fp == nullptr) {
        return false;
    }
    // [GoodCode][API-13] 추가 모드("a")로 연 파일에 쓰기
    int written = std::fprintf(fp, "%s\n", note.c_str());
    std::fclose(fp);
    return written > 0;
}

}  // namespace transfer
}  // namespace board
