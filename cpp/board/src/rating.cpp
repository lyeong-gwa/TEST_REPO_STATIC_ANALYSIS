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

// 항목별 표시 문구
const char* grade_text(ReviewGrade grade) {
    switch (grade) {
        case GRADE_BAD:
            return "별로";
        case GRADE_GOOD:
            return "좋음";
        case GRADE_BEST:
            return "최고";
        default:
            return "보통";
    }
}

const char* source_text(ReviewSource source) {
    switch (source) {
        case SOURCE_MOBILE:
            return "모바일";
        case SOURCE_IMPORT:
            return "이전 시스템";
        default:
            return "웹";
    }
}

const char* state_text(ReviewState state) {
    switch (state) {
        case REVIEW_HIDDEN:
            return "숨김";
        case REVIEW_REPORTED:
            return "신고됨";
        default:
            return "공개";
    }
}

const char* badge_text(ReviewBadge badge) {
    switch (badge) {
        case BADGE_BEST:
            return "베스트";
        case BADGE_VERIFIED:
            return "인증";
        default:
            return "없음";
    }
}

}  // namespace

Review::Review(long id, int stars) : id_(id), stars_(stars) {}

// [GoodCode][OOP-58] 초기화 목록에서 위임 생성자 사용
Review::Review(long id) : Review(id, kDefaultStars) {}

double average_stars(const std::vector<Review>& reviews) {
    if (reviews.empty()) {
        return 0.0;
    }
    double sum = 0.0;
    for (std::size_t i = 0; i < reviews.size(); ++i) {
        sum += reviews[i].stars();
    }
    // [GoodCode][DOC-03] 반올림 없이 그대로 반환한다는 설명으로 대체
    // 반올림은 화면에서 처리한다
    return sum / static_cast<double>(reviews.size());
}

int count_rated(const std::vector<Review>& reviews) {
    int hasStars = 0;
    int rated = 0;
    for (std::size_t i = 0; i < reviews.size(); ++i) {
        const Review& current = reviews[i];
        // [GoodCode][STY-28] 비교식을 괄호로 묶어 대입 의도를 분명히 함
        hasStars = (current.stars() > 0);
        if (hasStars) {
            rated++;
        }
    }
    // [GoodCode][BLK-04] 조건에 맞는 처리(로그)를 구현
    if (rated == 0) {
        logging::write(logging::LEVEL_DEBUG, "no rated reviews in %d entries", static_cast<int>(reviews.size()));
    }
    return rated;
}

bool has_same_average(double a, double b) {
    // [GoodCode][TYP-22] 허용 오차 이내인지 비교
    return std::fabs(a - b) < kAverageEpsilon;
}

bool is_tie(double first, double second) {
    // [GoodCode][TYP-22] 허용 오차 이내인지 비교
    if (std::fabs(first - second) < kAverageEpsilon) {
        return true;
    }
    return false;
}

bool is_better(int a, int b) {
    // [GoodCode][STY-10] 두 후기의 별점을 비교
    return a > b;
}

bool is_valid_stars(int minStars, int stars, int maxStars) {
    // [GoodCode][STY-20] 논리 연산자로 범위 검사
    if (minStars <= stars && stars <= maxStars) {
        return true;
    }
    return false;
}

bool is_featured(const Review& review, int likes, bool verified, bool pinned) {
    bool best = review.badge == BADGE_BEST;
    bool top = review.grade == GRADE_BEST;
    // [GoodCode][CTL-27] 조건을 의미 단위로 나눠 이름을 붙임
    bool byLikes = (verified && likes >= 10) || (pinned && likes >= 5) || (best && likes >= 3);
    bool byBadge = (verified && pinned) || (top && likes >= 20);
    bool byStars = top && verified && review.stars() == kMaxStars;
    return byLikes || byBadge || byStars;
}

// [GoodCode][FUN-17] 항목별 판단은 위의 도우미 함수로 분리하고 여기서는 조합만 한다
std::string describe_review(const Review& review) {
    std::string text;
    text.append(grade_text(review.grade));
    text.append(" / ").append(source_text(review.source));
    text.append(" / ").append(state_text(review.state));
    text.append(" / ").append(badge_text(review.badge));
    return text;
}

void hide_review(Review& review) {
    // [GoodCode][STY-30] 대입 연산자 사용
    review.state = REVIEW_HIDDEN;
}

bool is_last_review(ReviewNode* node) {
    // [GoodCode][NUL-05] 필드 값을 검사
    if (node->next == 0) {
        return true;
    }
    return false;
}

const char* badge_name(const Review& review) {
    ReviewBadge badge = review.badge;
    // [GoodCode][STY-29] 동등 비교 연산자(==) 사용
    if (badge == BADGE_BEST) {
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
    // [GoodCode][EXC-22] const 참조로 catch
    } catch (const BoardError& error) {
        logging::write(logging::LEVEL_DEBUG, "bad stars (%d)", static_cast<int>(error.code()));
        return kDefaultStars;
    }
}

int stars_or_zero(const std::string& text) {
    try {
        return parse_stars(text);
    } catch (const std::bad_alloc&) {
        return -1;
    // [GoodCode][EXC-23] catch 한 예외 객체를 해제
    } catch (BoardError* error) {
        logging::write(logging::LEVEL_DEBUG, "bad stars: %s", error->what());
        delete error;
        return 0;
    }
}

int sum_helpful(const int* votes, int count) {
    int total = 0;
    for (int i = 0; i < count; i++) {
        // [GoodCode][DCL-10] 매개변수와 다른 이름 사용
        int helpful = votes[i];
        total += helpful;
    }
    return total;
}

int bonus_points(const int* stars, int n) {
    int bonus = 0;
    for (int i = 0; i < n; i++) {
        // [GoodCode][DCL-10] 다른 이름 사용
        int perReview = stars[i] >= kMaxStars ? 10 : 0;
        bonus += perReview;
    }
    return bonus;
}

std::string first_visible_text(const std::vector<Review>& reviews) {
    std::string out;
    if (reviews.empty()) {
        return out;
    }
    std::size_t idx = 0;
    while (idx < reviews.size()) {
        if (reviews[idx].state != REVIEW_VISIBLE) {
            idx++;
            // [GoodCode][CTL-09] 실제 반복 조건(while)을 사용하므로 continue 가 다음 반복으로 이어진다
            continue;
        }
        out.append(reviews[idx].text);
        out.append("\n");
        idx++;
    }
    return out;
}

std::string reviewer_label(MemberRole role) {
    char label[32];
    // [GoodCode][COL-28] 함수가 요구하는 크기(32)로 배열 선언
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
    // [GoodCode][NUL-11] NULL 검사 없이 바로 해제
    free(text);
}

}  // namespace rating
}  // namespace board
