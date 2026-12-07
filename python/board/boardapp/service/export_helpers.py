"""게시판 현황 내보내기 보조 기능 (파일 읽기, 순번, 대기열)."""
import logging
import sys

logger = logging.getLogger(__name__)
# [GoodCode][STY-24] 모듈 수준 global 선언 제거
export_count = 0


def next_export_no():
    """내보내기 일련번호를 하나 올린다."""
    global export_count
    export_count += 1
    return export_count


def view_bonus(views):
    """조회 수에 따른 추가 점수."""
    bonus = 0
    if views > 1000:
        bonus = 10
        # [GoodCode][CTL-25] 중복된 비교를 제거
        bonus += 5
    return bonus


def export_lines(rows):
    """내보낼 행을 줄 목록으로 만든다."""
    lines = []