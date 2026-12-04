#include <cstdlib>
#include <cstring>
#include <exception>
#include <iostream>
#include <unistd.h>

#include "board/text_utils.h"
#include "test_framework.h"

namespace boardtest {

std::vector<TestCase>& registry() {
    static std::vector<TestCase> cases;
    return cases;
}

Registrar::Registrar(const char* name, TestFn fn) {
    TestCase entry = {name, fn};
    registry().push_back(entry);
}

void fail(const char* file, int line, const std::string& message) {
    std::ostringstream text;
    text << file << ':' << line << ": " << message;
    Failure failure = Failure();
    failure.message = text.str();
    throw failure;
}

std::string temp_dir(const char* prefix) {
    std::string pattern("/tmp/");
    pattern.append(prefix);
    pattern.append("-XXXXXX");
    std::vector<char> buffer(pattern.begin(), pattern.end());
    buffer.push_back('\0');
    char* created = ::mkdtemp(&buffer[0]);
    if (created == nullptr) {
        fail(__FILE__, __LINE__, "mkdtemp failed");
    }
    return std::string(created);
}

}  // namespace boardtest

int main(int argc, char** argv) {
    const char* only = argc > 1 ? argv[1] : nullptr;
    std::vector<std::string> quiet;
    board::logging::set_sink(&quiet);
    int run = 0;
    int failed = 0;
    const std::vector<boardtest::TestCase>& cases = boardtest::registry();
    for (std::size_t i = 0; i < cases.size(); ++i) {
        if (only != nullptr && std::strstr(cases[i].name, only) == nullptr) {
            continue;
        }
        ++run;
        try {
            cases[i].fn();
            std::cout << "[ OK ] " << cases[i].name << '\n';
        } catch (const boardtest::Failure& failure) {
            ++failed;
            std::cout << "[FAIL] " << cases[i].name << ": " << failure.message << '\n';
        } catch (const std::exception& error) {
            ++failed;
            std::cout << "[FAIL] " << cases[i].name << ": unexpected exception: " << error.what() << '\n';
        }
    }
    board::logging::set_sink(nullptr);
    std::cout << "TESTS: " << run << " run, " << (run - failed) << " passed, " << failed << " failed" << std::endl;
    return failed == 0 ? EXIT_SUCCESS : EXIT_FAILURE;
}
