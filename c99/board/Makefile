# 게시판 코어 (C99) - 정적 라이브러리, 관리 CLI, 테스트 실행기
#   make            빌드 (build/libboard.a, build/board-cli, build/board-tests)
#   make test       테스트 실행
#   make clean
# 경고를 오류로: make EXTRA_WARN="-Werror -pedantic"

CSTD     := -std=c99
WARN     ?= -Wall -Wextra
CFLAGS   ?= -O2 -g
CPPFLAGS += -D_POSIX_C_SOURCE=200809L -Iinclude
AR       ?= ar
BUILD    ?= build

LIB_SRC  := $(wildcard src/*.c)
LIB_OBJ  := $(patsubst %.c,$(BUILD)/%.o,$(LIB_SRC))
TEST_SRC := $(wildcard tests/*.c)
TEST_OBJ := $(patsubst %.c,$(BUILD)/%.o,$(TEST_SRC))
CLI_OBJ  := $(BUILD)/cli/board_cli.o
HEADERS  := $(wildcard include/board/*.h) tests/unit.h

.PHONY: all test clean

all: $(BUILD)/libboard.a $(BUILD)/board-cli $(BUILD)/board-tests

$(BUILD)/libboard.a: $(LIB_OBJ)
	$(AR) rcs $@ $^

$(BUILD)/board-cli: $(CLI_OBJ) $(BUILD)/libboard.a
	$(CC) $(LDFLAGS) -o $@ $^

$(BUILD)/board-tests: $(TEST_OBJ) $(BUILD)/libboard.a
	$(CC) $(LDFLAGS) -o $@ $^

$(BUILD)/%.o: %.c $(HEADERS)
	@mkdir -p $(dir $@)
	$(CC) $(CSTD) $(CPPFLAGS) $(WARN) $(EXTRA_WARN) $(CFLAGS) -c -o $@ $<

test: $(BUILD)/board-tests
	./$(BUILD)/board-tests

clean:
	rm -rf $(BUILD)
