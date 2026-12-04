// 외부 의존성 없는 작은 테스트 러너
#ifndef BOARD_TEST_FRAMEWORK_H
#define BOARD_TEST_FRAMEWORK_H

#include <sstream>
#include <string>
#include <vector>

namespace boardtest {

typedef void (*TestFn)();

struct TestCase {
    const char* name;
    TestFn fn;
};

struct Failure {
    std::string message;
};

std::vector<TestCase>& registry();
void fail(const char* file, int line, const std::string& message);
std::string temp_dir(const char* prefix);

class Registrar {
public:
    Registrar(const char* name, TestFn fn);
};

struct Location {
    const char* file;
    int line;
};

template <typename A, typename B>
void check_equal(const A& actual, const B& expected, const Location& where, const char* expr) {
    if (!(actual == expected)) {
        std::ostringstream message;
        message << expr << " -> actual [" << actual << "] expected [" << expected << "]";
        fail(where.file, where.line, message.str());
    }
}

}  // namespace boardtest

#define TEST(name)                                                    \
    static void name();                                               \
    static boardtest::Registrar name##_registrar(#name, &name);       \
    static void name()

#define CHECK(cond)                                      \
    do {                                                 \
        if (!(cond)) {                                   \
            boardtest::fail(__FILE__, __LINE__, #cond);  \
        }                                                \
    } while (0)

#define CHECK_EQ(actual, expected) \
    boardtest::check_equal((actual), (expected), boardtest::Location{__FILE__, __LINE__}, #actual)

#define CHECK_THROWS_CODE(stmt, expectedCode)                                      \
    do {                                                                           \
        bool thrown = false;                                                       \
        try {                                                                      \
            stmt;                                                                  \
        } catch (const board::BoardError& error) {                                 \
            thrown = true;                                                         \
            CHECK_EQ(static_cast<int>(error.code()), static_cast<int>(expectedCode)); \
        }                                                                          \
        if (!thrown) {                                                             \
            boardtest::fail(__FILE__, __LINE__, "expected BoardError: " #stmt);   \
        }                                                                          \
    } while (0)

#endif
