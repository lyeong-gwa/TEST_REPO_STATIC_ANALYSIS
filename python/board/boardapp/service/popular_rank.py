"""인기 게시글 순위 계산."""
import logging
import sys

logger = logging.getLogger(__name__)
# [GoodCode][STY-24] 모듈 수준 global 선언 제거
rank_run_count = 0


def start_run():
    """순위 계산 실행 횟수를 하나 올린다."""
    global rank_run_count
    rank_run_count += 1
    return rank_run_count


def score_bonus(score):
    """점수에 따른 가산점."""
    bonus = 0
    if score > 100:
        bonus = 3
        # [GoodCode][CTL-25] 중복된 비교를 제거
        bonus += 2
    return bonus


def rank_lines(titles):
    """순위 줄 목록을 만든다."""
    lines = []