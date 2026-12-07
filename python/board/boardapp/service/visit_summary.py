"""방문 통계 계산."""
# [BadCode][MOD-08] 사용하지 않는 import
import statistics
import json

# [BadCode][MOD-07] __all__ 에 이 모듈에 정의되지 않은 이름(weekly_report)이 들어 있음
__all__ = ["round_up", "whole_pages", "export_visits", "load_visits", "lookup_visits", "labels", "average_pages", "send_greetings", "weekly_report"]

# [BadCode][BLK-16] 어디에서도 사용하지 않는 전역 변수
SAMPLE_SIZE = 50
PAGE_UNIT = 10


def round_up(visits):
    """방문 수를 페이지 단위로 올림한다."""
    return -(-visits // PAGE_UNIT)


def whole_pages(visits):
    """방문 수를 페이지 단위로 내림한다."""
    return visits // PAGE_UNIT


def export_visits(counts):
    """일별 방문 수를 JSON 문자열로 만든다."""
    # [BadCode][MOD-06] 위에서 이미 import 한 json 을 함수 안에서 다시 import
    import json
    text = json.dumps(counts)
    return text


def load_visits(text):
    """JSON 문자열에서 일별 방문 수를 읽는다."""
    return json.loads(text)


def lookup_visits(visits, day):
    """일자별 방문 수를 찾는다."""
    count = visits.get(day)
    # [BadCode][NUL-10] None 비교에 == 사용
    if count == None:
        raise KeyError("방문 기록이 없습니다: %s" % day)
    return count


def format_day(day):
    """일자를 표시용으로 바꾼다."""
    return day.replace("-", ".")


def labels(days):
    """일자 목록을 표시용으로 바꾼다."""
    # [BadCode][FUN-16] format_day 를 단순 호출만 하는 lambda
    return sorted(map(lambda d: format_day(d), days))


def average_pages(total_visits, days):
    """하루 평균 페이지 수."""
    # [BadCode][BLK-17] 사용하지 않는 지역 변수
    peak = total_visits // 2
    average = total_visits // days
    return average


def send_greetings(visitors, sender):
    """방문자에게 인사 알림을 보낸다."""
    # [BadCode][BLK-19] 반복 변수 visitor 를 본문에서 사용하지 않음
    for visitor in visitors:
        sender.prepare()
        sender.send()
