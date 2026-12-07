"""조회수와 좋아요 수를 짧은 표기로 바꾸는 도우미."""
# [BadCode][MOD-04] 모듈이 자기 자신을 import 함
import boardapp.support.counters
import math


def thousands(count):
    """1000 단위로 소수 첫째 자리까지 줄인 문자열을 돌려준다."""
    return f"{math.floor(count / 100) / 10:.1f}K"


def short_count(count):
    """1000 이상이면 K 단위로, 아니면 그대로 문자열로 만든다."""
    label = boardapp.support.counters.thousands(count) if count >= 1000 else str(count)
    return label
