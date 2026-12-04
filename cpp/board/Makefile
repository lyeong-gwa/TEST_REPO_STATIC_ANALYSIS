# 게시판 코어 (C++) 빌드
#   make            라이브러리 + CLI + 테스트 러너 빌드
#   make test       테스트 실행
#   make clean
# 본체는 gnu++14, src/legacy/ 는 구 관리도구와 같은 gnu++98 로 빌드한다 (README 참고).

CXX      ?= g++
CXXSTD   ?= -std=gnu++14
LEGACYSTD ?= -std=gnu++98
CXXFLAGS ?= -O1 -g
WARNINGS ?= -Wall -Wextra
CPPFLAGS += -Iinclude
LDLIBS   += -pthread
BUILD    ?= build

LIB_SRCS := src/text_utils.cpp \
            src/log_format.cpp \
            src/board_store.cpp \
            src/member_service.cpp \
            src/post_service.cpp \
            src/search_service.cpp \
            src/attachment_store.cpp \
            src/notification_service.cpp \
            src/audit_log.cpp \
            src/statistics.cpp
LEGACY_SRCS := src/legacy/legacy_console.cpp
APP_SRCS := app/main.cpp
TEST_SRCS := tests/test_main.cpp \
             tests/test_text_utils.cpp \
             tests/test_services.cpp \
             tests/test_storage.cpp

LIB_OBJS  := $(LIB_SRCS:%.cpp=$(BUILD)/%.o) $(LEGACY_SRCS:%.cpp=$(BUILD)/%.o)
APP_OBJS  := $(APP_SRCS:%.cpp=$(BUILD)/%.o)
TEST_OBJS := $(TEST_SRCS:%.cpp=$(BUILD)/%.o)

LIB   := $(BUILD)/libboard.a
APP   := $(BUILD)/board
TESTS := $(BUILD)/board_tests

.PHONY: all test clean

all: $(LIB) $(APP) $(TESTS)

$(LIB): $(LIB_OBJS)
	ar rcs $@ $^

$(APP): $(APP_OBJS) $(LIB)
	$(CXX) $(CXXFLAGS) -o $@ $(APP_OBJS) $(LIB) $(LDLIBS)

$(TESTS): $(TEST_OBJS) $(LIB)
	$(CXX) $(CXXFLAGS) -o $@ $(TEST_OBJS) $(LIB) $(LDLIBS)

$(BUILD)/src/legacy/%.o: src/legacy/%.cpp
	@mkdir -p $(dir $@)
	$(CXX) $(LEGACYSTD) $(CXXFLAGS) $(WARNINGS) $(CPPFLAGS) -c $< -o $@

$(BUILD)/%.o: %.cpp
	@mkdir -p $(dir $@)
	$(CXX) $(CXXSTD) $(CXXFLAGS) $(WARNINGS) -pthread $(CPPFLAGS) -c $< -o $@

test: $(TESTS)
	./$(TESTS)

clean:
	rm -rf $(BUILD)
