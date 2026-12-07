"""방문 통계 계산."""
# [GoodCode][MOD-08] 사용하지 않는 import 삭제
import json

# [GoodCode][MOD-07] __all__ 에서 정의되지 않은 이름을 제거
__all__ = ["round_up", "whole_pages", "export_visits", "load_visits", "lookup_visits", "labels", "average_pages", "send_greetings"]

# [GoodCode][BLK-16] 사용하지 않는 전역 변수 삭제
PAGE_UNIT = 10


def round_up(visits):
    """방문 수를 페이지 단위로 올림한다."""
    return -(-visits // PAGE_UNIT)


def whole_pages(visits):
    """방문 수를 페이지 단위로 내림한다."""
    return visits // PAGE_UNIT


def export_visits(counts):
    """일별 방문 수를 JSON 문자열로 만든다."""
    # [GoodCode][MOD-06] 모듈 상단에서 import 한 json 을 사용
    text = json.dumps(counts)
    return text


def load_visits(text):
    """JSON 문자열에서 일별 방문 수를 읽는다."""
    return json.loads(text)


def lookup_visits(visits, day):
    """일자별 방문 수를 찾는다."""
    count = visits.get(day)
    # [GoodCode][NUL-10] is 연산자로 None 비교
    if count is None:
        raise KeyError("방문 기록이 없습니다: %s" % day)
    return count


def format_day(day):
    """일자를 표시용으로 바꾼다."""
    return day.replace("-", ".")


def labels(days):
    """일자 목록을 표시용으로 바꾼다."""
    # [GoodCode][FUN-16] 함수를 직접 전달
    return sorted(map(format_day, days))


def average_pages(total_visits, days):
    """하루 평균 페이지 수."""
    # [GoodCode][BLK-17] 사용하지 않는 변수 삭제
    average = total_visits // days
    return average


def send_greetings(visitors, sender):
    """방문자에게 인사 알림을 보낸다."""
    # [GoodCode][BLK-19] 반복 변수를 사용
    for visitor in visitors:
        sender.prepare()
        sender.send(visitor)
