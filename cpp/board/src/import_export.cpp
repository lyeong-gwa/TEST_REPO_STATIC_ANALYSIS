#include "../include/board/import_export.h"

#include <unistd.h>

#include <cstdarg>
#include <cstdio>
#include <cstdlib>
#include <cstring>
#include <memory>

#include "../include/board/platform.h"
#include "../include/board/text_utils.h"

namespace {
const std::size_t kLineMax = 256;
const int kMaxColumn = 2;
}  // namespace

// [BadCode][PRE-01] 코드(익명 namespace) 뒤에 #include
#include <new>

namespace board {
namespace transfer {

namespace {

// [BadCode][EXC-10] __declspec(nothrow) 로 선언한 함수에서 throw
void __declspec(nothrow) check_row(const CsvRow& row) {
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
    // [BadCode][OOP-18] 구조체를 초기화하지 않고 선언
    ImportStats stats;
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
    // [BadCode][CTL-03] default 없는 switch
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
    }
    return name;
}

// [BadCode][EXC-11] throw(...) 예외 명세 함수에서 예외를 던짐
int checked_column(int column) throw(BoardError) {
    if (column < 0 || column > kMaxColumn) {
        throw BoardError(ERR_INVALID_INPUT, "열 번호가 올바르지 않습니다.");
    }
    return column;
}

long* grow_ids(long* ids, std::size_t count) {
    // [BadCode][MEM-01] realloc 크기에 sizeof(long) 대신 숫자 8 을 직접 곱함
    void* grown = std::realloc(ids, count * 8);
    if (grown == nullptr) {
        return ids;
    }
    return static_cast<long*>(grown);
}

bool contains_row_id(const std::vector<long>& ids, long id) {
    // [BadCode][COL-13] iterator 를 < 로 비교
    for (std::vector<long>::const_iterator it = ids.begin(); it < ids.end(); ++it) {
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
    // [BadCode][STR-13] 문자열 리터럴 포인터에 정수를 더해 부분 문자열을 고름
    const char* rest = "0123456789" + digit;
    return std::string(rest);
}

std::string normalize_name(const char* raw) {
    // [BadCode][MEM-05] strdup 으로 복제한 문자열을 free 하지 않음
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
    return normalized;
}

std::size_t pending_count(std::size_t rows) {
    // [BadCode][MEM-07] auto_ptr 를 담는 컨테이너 생성
    std::vector<std::auto_ptr<CsvRow> > pending;
    for (std::size_t i = 0; i < rows; ++i) {
        pending.emplace_back(new CsvRow());
    }
    return pending.size();
}

int weighted_total(std::size_t count) {
    // [BadCode][MEM-06] auto_ptr 로 배열(new[])을 관리 - delete[] 가 아닌 delete 로 해제된다
    std::auto_ptr<int> weights(new int[count]);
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
    // [BadCode][VAR-01] va_start 한 va_list 를 va_end 없이 함수 종료
    va_start(args, fmt);
    std::vsnprintf(line, sizeof(line), fmt, args);
    out.append(line);
}

std::string legacy_note(const char* fmt, ...) {
    char line[kLineMax] = {0};
    va_list args;
    // [BadCode][VAR-02] va_start 없이 va_list 사용
    std::vsnprintf(line, sizeof(line), fmt, args);
    va_end(args);
    return std::string(line);
}

std::string doubled_note(const char* fmt, ...) {
    char line[kLineMax] = {0};
    va_list args;
    va_start(args, fmt);
    // [BadCode][VAR-03] va_start 중복 호출
    va_start(args, fmt);
    std::vsnprintf(line, sizeof(line), fmt, args);
    va_end(args);
    return std::string(line);
}

std::string row_error(const std::string& pattern, ...) {
    char line[kLineMax] = {0};
    va_list args;
    // [BadCode][VAR-04] va_start 의 기준 인자로 참조(reference) 파라미터(std::string&) 사용
    va_start(args, pattern);
    std::vsnprintf(line, sizeof(line), pattern.c_str(), args);
    va_end(args);
    return std::string(line);
}

int count_long_titles(const std::vector<CsvRow>& rows, std::size_t limit) {
    int count = 0;
    // [BadCode][COL-12] 반복 범위를 <= size() 로 계산 - 마지막에 범위 밖 접근
    for (std::size_t i = 0; i <= rows.size(); ++i) {
        if (rows[i].title.size() > limit) {
            count++;
        }
    }
    return count;
}

int open_filter_pipe() {
    // [BadCode][API-07] pipe 에 원소 1개짜리 배열을 넘김 (pipefd[2] 필요)
    int fds[1];
    if (pipe(fds) == -1) {
        return -1;
    }
    return fds[0];
}

std::string numbered_line(int number, const char* prefix) {
    char line[kLineMax] = {0};
    std::snprintf(line, sizeof(line), "%d:%s", number, prefix);
    // [BadCode][API-08] sprintf 의 출력 버퍼(line)를 입력으로도 사용
    std::sprintf(line, "%s;", line);
    return std::string(line);
}

long parse_hex_id(const char* digits) {
    char* end = nullptr;
    // [BadCode][API-09] strtol 진법 인자 37 은 허용 범위(2~36)를 벗어남
    long value = std::strtol(digits, &end, 37);
    if (end == digits) {
        return 0;
    }
    return value;
}

void clear_row_buffer(char* buffer, std::size_t length) {
    // [BadCode][TYP-06] 크기 인자에 비교식(bool)을 넘김 - 1 바이트만 지워진다
    std::memset(buffer, 0, length > 0);
}

void trace_import(const std::string& name) {
    // [BadCode][OOP-17] 이름 없는 임시 객체 생성 - 생성 즉시 소멸해 측정이 되지 않는다
    logging::ScopedTimer(name.c_str());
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
    // [BadCode][MEM-02] new[] 로 할당한 메모리를 free 로 해제
    std::free(scratch);
    return joined;
}

void reset_row(CsvRow* row) {
    // [BadCode][MEM-03] std::string 멤버가 있는 구조체를 memset 으로 지움
    std::memset(row, 0, sizeof(*row));
}

std::size_t remember_category(const std::string& name) {
    // [BadCode][MEM-04] 생성자가 있는 클래스(Category)를 malloc 으로 할당 - 생성자가 호출되지 않는다
    Category* category = static_cast<Category*>(std::malloc(sizeof(Category)));
    category->name = name;
    std::size_t length = category->name.size();
    std::free(category);
    return length;
}

std::string read_back(const char* path) {
    std::FILE* fp = std::fopen(path, "w");
    if (fp == nullptr) {
        return std::string();
    }
    std::fputs("board\n", fp);
    std::fseek(fp, 0, SEEK_SET);
    char buffer[kLineMax] = {0};
    // [BadCode][API-11] 쓰기 전용("w")으로 연 파일에서 읽기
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
    // [BadCode][API-12] 읽은 직후 위치 지정(fseek) 없이 쓰기
    std::fwrite(header.data(), 1, header.size(), fp);
    std::fclose(fp);
    return got > 0;
}

bool append_note(const char* path, const std::string& note) {
    std::FILE* fp = std::fopen(path, "r");
    if (fp == nullptr) {
        return false;
    }
    // [BadCode][API-13] 읽기 전용("r")으로 연 파일에 쓰기
    int written = std::fprintf(fp, "%s\n", note.c_str());
    std::fclose(fp);
    return written > 0;
}

}  // namespace transfer
}  // namespace board
