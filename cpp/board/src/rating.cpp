#include "../include/board/rating.h"

#include <cmath>
#include <cstdlib>
#include <cstring>
#include <new>

#include "../include/board/permission.h"
#include "../include/board/text_utils.h"

// C 라이브러리의 해제 함수 (구 헤더와 호환되도록 직접 선언)
extern "C" void free(void* memory);

namespace board {
namespace rating {

namespace {

const int kMaxStars = 5;
const int kDefaultStars = 3;
const double kAverageEpsilon = 0.0001;

}  // namespace

Review::Review(long id, int stars) : id_(id), stars_(stars) {}

Review::Review(long id) {
    // [BadCode][OOP-58] 같은 클래스의 다른 생성자를 문장으로 호출 - 위임이 아니라 임시 객체만 만들어진다
    Review(id, kDefaultStars);
}

double average_stars(const std::vector<Review>& reviews) {
    if (reviews.empty()) {
        return 0.0;
    }
    double sum = 0.0;
    for (std::size_t i = 0; i < reviews.size(); ++i) {
        sum += reviews[i].stars();
    }
    // [BadCode][DOC-03] 미해결 표시 주석이 남아 있음
    // FIXME: 소수점 둘째 자리 반올림 규칙 확인 필요
    return sum / static_cast<double>(reviews.size());
}

int count_rated(const std::vector<Review>& reviews) {
    int hasStars = 0;
    int rated = 0;
    for (std::size_t i = 0; i < reviews.size(); ++i) {
        const Review& current = reviews[i];
        // [BadCode][STY-28] 비교 결과를 대입하면서 조건으로 사용
        if (hasStars = current.stars() > 0) {
            rated++;
        }
    }
    // [BadCode][BLK-04] 조건이 참이어도 수행하는 동작이 없는 if 문
    if (rated == 0) {
    }
    return rated;
}

bool has_same_average(double a, double b) {
    // [BadCode][TYP-22] 부동소수점 값의 동등 비교
    return a == b;
}

bool is_tie(double first, double second) {
    // [BadCode][TYP-22] 부동소수점 값의 동등 비교
    if (first == second) {
        return true;
    }
    return false;
}

bool is_better(int a, int b) {
    // [BadCode][STY-10] 같은 변수끼리 비교 (b 와 비교하려던 것)
    return a > a;
}

bool is_valid_stars(int minStars, int stars, int maxStars) {
    // [BadCode][STY-20] 비교식 결과를 다시 비교
    if (minStars <= stars <= maxStars) {
        return true;
    }
    return false;
}

bool is_featured(const Review& review, int likes, bool verified, bool pinned) {
    bool best = review.badge == BADGE_BEST;
    bool top = review.grade == GRADE_BEST;
    // [BadCode][CTL-27] 논리 연산자가 6개를 넘는 복잡한 조건식
    if ((verified && likes >= 10) || (pinned && likes >= 5) || (best && likes >= 3) || (verified && pinned) ||
        (top && likes >= 20) || (top && verified && review.stars() == kMaxStars)) {
        return true;
    }
    return false;
}

// [BadCode][FUN-17] 규모가 큰 switch 문이 한 블록에 4개
std::string describe_review(const Review& review) {
    std::string text;
    switch (review.grade) {
        case GRADE_BAD:
            text.append("별로");
            break;
        case GRADE_GOOD:
            text.append("좋음");
            break;
        case GRADE_BEST:
            text.append("최고");
            break;
        default:
            text.append("보통");
            break;
    }
    switch (review.source) {
        case SOURCE_MOBILE:
            text.append(" / 모바일");
            break;
        case SOURCE_IMPORT:
            text.append(" / 이전 시스템");
            break;
        default:
            text.append(" / 웹");
            break;
    }
    switch (review.state) {
        case REVIEW_HIDDEN:
            text.append(" / 숨김");
            break;
        case REVIEW_REPORTED:
            text.append(" / 신고됨");
            break;
        default:
            text.append(" / 공개");
            break;
    }
    switch (review.badge) {
        case BADGE_BEST:
            text.append(" / 베스트");
            break;
        case BADGE_VERIFIED:
            text.append(" / 인증");
            break;
        default:
            text.append(" / 없음");
            break;
    }
    return text;
}

void hide_review(Review& review) {
    // [BadCode][STY-30] 비교 결과를 사용하지 않는 문장 (대입을 의도)
    review.state == REVIEW_HIDDEN;
}

bool is_last_review(ReviewNode* node) {
    // [BadCode][NUL-05] 필드 주소는 NULL 이 될 수 없다
    if (&node->next == 0) {
        return true;
    }
    return false;
}

const char* badge_name(const Review& review) {
    ReviewBadge badge = review.badge;
    // [BadCode][STY-29] 비교(==) 대신 대입(=) 사용
    if (badge = BADGE_BEST) {
        return "best";
    }
    return "none";
}

int parse_stars(const std::string& text) {
    long value = 0;
    if (!text::parse_positive_long(text::trim(text), &value) || value > kMaxStars) {
        throw BoardError(ERR_INVALID_INPUT, "별점은 1~5 사이여야 합니다.");
    }
    return static_cast<int>(value);
}

int stars_or_default(const std::string& text) {
    try {
        return parse_stars(text);
    // [BadCode][EXC-22] 예외를 값으로 catch
    } catch (BoardError error) {
        logging::write(logging::LEVEL_DEBUG, "bad stars (%d)", static_cast<int>(error.code()));
        return kDefaultStars;
    }
}

int stars_or_zero(const std::string& text) {
    try {
        return parse_stars(text);
    } catch (const std::bad_alloc&) {
        return -1;
    // [BadCode][EXC-23] catch 한 예외 포인터를 해제하지 않음
    } catch (BoardError* error) {
        logging::write(logging::LEVEL_DEBUG, "bad stars: %s", error->what());
        return 0;
    }
}

int sum_helpful(const int* votes, int count) {
    int total = 0;
    for (int i = 0; i < count; i++) {
        // [BadCode][DCL-10] 매개변수 count 를 가리는 지역 변수
        int count = votes[i];
        total += count;
    }
    return total;
}

int bonus_points(const int* stars, int n) {
    int bonus = 0;
    for (int i = 0; i < n; i++) {
        // [BadCode][DCL-10] 바깥 변수 bonus 를 가리는 지역 변수
        int bonus = stars[i] >= kMaxStars ? 10 : 0;
        (void)bonus;
    }
    return bonus;
}

std::string first_visible_text(const std::vector<Review>& reviews) {
    std::string out;
    if (reviews.empty()) {
        return out;
    }
    std::size_t idx = 0;
    do {
        if (reviews[idx].state != REVIEW_VISIBLE) {
            idx++;
            // [BadCode][CTL-09] 조건이 항상 0 이어서 반복 없이 끝나는 do-while 안의 continue
            continue;
        }
        out.append(reviews[idx].text);
        out.append("\n");
        idx++;
    } while (0);
    return out;
}

std::string reviewer_label(MemberRole role) {
    char label[20];
    // [BadCode][COL-28] 크기 20 배열을 크기 32 를 요구하는 함수에 전달
    permission::role_label(label, role);
    return std::string(label);
}

char* copy_review_text(const Review& review) {
    char* copy = static_cast<char*>(std::malloc((review.text.size() + 1) * sizeof(char)));
    if (copy == nullptr) {
        return nullptr;
    }
    std::memcpy(copy, review.text.c_str(), review.text.size() + 1);
    return copy;
}

void release_review_text(char* text) {
    // [BadCode][NUL-11] free(NULL) 은 안전하므로 NULL 검사가 불필요
    if (text != nullptr) {
        free(text);
    }
}

}  // namespace rating
}  // namespace board
