// 게시글 후기(별점) 집계
#ifndef BOARD_RATING_H
#define BOARD_RATING_H

#include <cstddef>
#include <string>
#include <vector>

#include "domain.h"

namespace board {
namespace rating {

enum ReviewGrade { GRADE_BAD = 0, GRADE_NORMAL = 1, GRADE_GOOD = 2, GRADE_BEST = 3 };
enum ReviewSource { SOURCE_WEB = 0, SOURCE_MOBILE = 1, SOURCE_IMPORT = 2 };
enum ReviewState { REVIEW_VISIBLE = 0, REVIEW_HIDDEN = 1, REVIEW_REPORTED = 2 };
enum ReviewBadge { BADGE_NONE = 0, BADGE_BEST = 1, BADGE_VERIFIED = 2 };

// 후기 한 건
class Review {
public:
    Review(long id, int stars);
    explicit Review(long id);

    long id() const { return id_; }
    int stars() const { return stars_; }

    ReviewGrade grade = GRADE_NORMAL;
    ReviewSource source = SOURCE_WEB;
    ReviewState state = REVIEW_VISIBLE;
    ReviewBadge badge = BADGE_NONE;
    std::string text;

private:
    long id_ = 0;
    int stars_ = 3;
};

// 후기 목록 연결 리스트 (최근 순)
struct ReviewNode {
    long id;
    ReviewNode* next;
};

double average_stars(const std::vector<Review>& reviews);
int count_rated(const std::vector<Review>& reviews);
bool has_same_average(double a, double b);
bool is_tie(double first, double second);
bool is_better(int a, int b);
bool is_valid_stars(int minStars, int stars, int maxStars);
bool is_featured(const Review& review, int likes, bool verified, bool pinned);
std::string describe_review(const Review& review);
void hide_review(Review& review);
bool is_last_review(ReviewNode* node);
const char* badge_name(const Review& review);

// 별점 문자열("1".."5") 파싱. 잘못된 값이면 BoardError.
int parse_stars(const std::string& text);
int stars_or_default(const std::string& text);
int stars_or_zero(const std::string& text);

int sum_helpful(const int* votes, int count);
int bonus_points(const int* stars, int n);

std::string first_visible_text(const std::vector<Review>& reviews);
std::string reviewer_label(MemberRole role);

char* copy_review_text(const Review& review);
void release_review_text(char* text);

}  // namespace rating
}  // namespace board

#endif
