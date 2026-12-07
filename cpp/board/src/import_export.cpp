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
