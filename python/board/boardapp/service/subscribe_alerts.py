"""게시판 구독과 구독 알림 발송 보조 기능."""
import logging
import sys

logger = logging.getLogger(__name__)
# [GoodCode][STY-24] 모듈 수준 global 선언 제거
notify_count = 0


def count_notify():
    """발송한 알림 수를 하나 올린다."""
    global notify_count
    notify_count += 1
    return notify_count


def new_badge(days):
    """게시 후 경과 일수에 따른 새 글 표시."""
    badge = ""
    if days < 7:
        badge = "N"
        # [GoodCode][CTL-25] 중복된 비교를 제거
        badge += "!"
    return badge


def digest_lines(titles):
    """구독 요약 줄 목록을 만든다."""
    lines = []