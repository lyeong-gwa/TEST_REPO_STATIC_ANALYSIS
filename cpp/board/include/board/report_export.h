// 게시글 통계 보고서 내보내기: 입력 검사, 열 이름, 내보내기 형식
#ifndef BOARD_REPORT_EXPORT_H
#define BOARD_REPORT_EXPORT_H

#include <string>

namespace board {
namespace report_export {

// 입력 검사 (잘못된 입력이면 예외)
void validate_range(int from, int to);
void require_title(const std::string& title);
void check_format(const std::string& format);
void check_page_size(int size);
void ensure_writable(bool locked);
void require_member(long memberId);

const char* column_label(int column);
const char* sheet_title(int boardNo, int year);
const char* file_suffix(int kind);

// 내보내기 작업. 끝났다고 표시(finish)한 뒤에 소멸해야 한다.
class ExportJob {
public:
    explicit ExportJob(const std::string& name);
    ~ExportJob();

    void finish();
    bool finished() const { return finished_; }
    const std::string& name() const { return name_; }

private:
    ExportJob(const ExportJob&) = delete;
    ExportJob& operator=(const ExportJob&) = delete;

    std::string name_;
    bool finished_;
};

// 내보내기 형식
// [BadCode][OOP-62] 가상 함수가 있는 기반 클래스의 소멸자가 virtual 이 아님
class ExportFormat {
public:
    ExportFormat() {}
    ~ExportFormat() {}

    virtual std::string extension() const { return ".txt"; }
    virtual std::string row(const std::string& left, const std::string& right) const {
        return left + " " + right;
    }
};

class CsvFormat : public ExportFormat {
public:
    std::string extension() const override { return ".csv"; }
    std::string row(const std::string& left, const std::string& right) const override {
        return left + "," + right;
    }
};

class JsonFormat : public ExportFormat {
public:
    std::string extension() const override { return ".json"; }
    std::string row(const std::string& left, const std::string& right) const override {
        return "[\"" + left + "\",\"" + right + "\"]";
    }
};

std::string export_row(const ExportFormat& format, const std::string& left, const std::string& right);

}  // namespace report_export
}  // namespace board

#endif
