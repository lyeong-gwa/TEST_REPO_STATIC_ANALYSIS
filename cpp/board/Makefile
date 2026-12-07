# 게시판 코어 (C++) 빌드
#   make            라이브러리 + CLI + 테스트 러너 빌드
#   make test       테스트 실행
#   make clean
# 본체는 gnu++14, src/legacy/ 는 구 관리도구와 같은 gnu++98 로 빌드한다 (README 참고).

CXX      ?= g++
CXXSTD   ?= -std=gnu++14
LEGACYSTD ?= -std=gnu++98
CSTD     ?= -std=gnu99
CXXFLAGS ?= -O1 -g
WARNINGS ?= -Wall -Wextra
CPPFLAGS += -Iinclude
LDLIBS   += -pthread
BUILD    ?= build

# ---- 소스 목록 -------------------------------------------------------------------------
# 모듈을 추가할 때는 해당 목록에 `+=` 한 줄만 덧붙인다 (다른 줄은 건드리지 않는다).
# LIB_SRCS    : 코어 라이브러리 (gnu++14)
# LEGACY_SRCS : 구 관리도구 연동 (gnu++98)
# C_SRCS      : 구 시스템과 공유하는 C 소스 (gnu99)
# TEST_SRCS   : 테스트 러너
LIB_SRCS :=
LIB_SRCS += src/text_utils.cpp
LIB_SRCS += src/log_format.cpp
LIB_SRCS += src/board_store.cpp
LIB_SRCS += src/member_service.cpp
LIB_SRCS += src/post_service.cpp
LIB_SRCS += src/search_service.cpp
LIB_SRCS += src/attachment_store.cpp
LIB_SRCS += src/notification_service.cpp
LIB_SRCS += src/audit_log.cpp
LIB_SRCS += src/statistics.cpp
LIB_SRCS += src/pagination.cpp
LIB_SRCS += src/permission.cpp
LIB_SRCS += src/moderation.cpp
LIB_SRCS += src/rating.cpp
LIB_SRCS += src/import_export.cpp
LIB_SRCS += src/post_view.cpp
LIB_SRCS += src/comment_view.cpp
LIB_SRCS += src/member_view.cpp

LIB_SRCS += src/bookmark.cpp
LIB_SRCS += src/page_nav.cpp
LIB_SRCS += src/access_flags.cpp
LIB_SRCS += src/tag_index.cpp
LIB_SRCS += src/attachment_cache.cpp
LIB_SRCS += src/report_export.cpp
LIB_SRCS += src/widget.cpp
LIB_SRCS += src/notice_banner.cpp
LIB_SRCS += src/legacy_text.cpp
LIB_SRCS += src/retry_queue.cpp
LIB_SRCS += src/engagement.cpp
LIB_SRCS += src/draft_buffer.cpp

LEGACY_SRCS :=
LEGACY_SRCS += src/legacy/legacy_console.cpp
LEGACY_SRCS += src/legacy/legacy_import.cpp

C_SRCS :=
C_SRCS += src/legacy/legacy_codes.c

APP_SRCS := app/main.cpp

TEST_SRCS :=
TEST_SRCS += tests/test_main.cpp
TEST_SRCS += tests/test_text_utils.cpp
TEST_SRCS += tests/test_services.cpp
TEST_SRCS += tests/test_storage.cpp
TEST_SRCS += tests/test_policies.cpp
TEST_SRCS += tests/test_post_view.cpp
TEST_SRCS += tests/test_comment_view.cpp
TEST_SRCS += tests/test_member_view.cpp

TEST_SRCS += tests/test_features.cpp

LIB_OBJS  := $(LIB_SRCS:%.cpp=$(BUILD)/%.o) $(LEGACY_SRCS:%.cpp=$(BUILD)/%.o) $(C_SRCS:%.c=$(BUILD)/%.o)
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

$(BUILD)/%.o: %.c
	@mkdir -p $(dir $@)
	$(CC) $(CSTD) $(CXXFLAGS) $(WARNINGS) $(CPPFLAGS) -c $< -o $@

$(BUILD)/%.o: %.cpp
	@mkdir -p $(dir $@)
	$(CXX) $(CXXSTD) $(CXXFLAGS) $(WARNINGS) -pthread $(CPPFLAGS) -c $< -o $@

test: $(TESTS)
	./$(TESTS)

clean:
	rm -rf $(BUILD)
