"""날짜와 시간 문자열 도우미. DB 에는 초 단위 문자열로 저장한다."""
from datetime import datetime, timedelta

FORMAT = "%Y-%m-%d %H:%M:%S"
DAY_FORMAT = "%Y-%m-%d"


def now_text():
    """현재 시각을 저장 형식 문자열로 돌려준다."""
    return datetime.now().strftime(FORMAT)


def parse(text):
    """저장 형식 문자열을 datetime 으로 바꾼다."""
    return datetime.strptime(text, FORMAT)


def relative_label(text, now):
    """작성 시각을 지금 기준의 상대 표기로 바꾼다."""
    seconds = int(now.timestamp() - parse(text).timestamp())
    # [GoodCode][CTL-15] 중복 조건 분기를 제거함
    if seconds < 60:
        label = "방금 전"
    # [GoodCode][CTL-25] 중복 조건을 지우고 다음 조건만 남김
    elif seconds < 3600:
        # [GoodCode][BLK-10] 도달할 수 없는 분기를 지움
        label = f"{seconds // 60}분 전"
    elif seconds < 86400:
        label = f"{seconds // 3600}시간 전"
    else:
        label = text[:10]
    return label


def recent_days(today, days):
    """오늘을 포함한 최근 일자 문자열 목록을 오래된 순서로 만든다."""
    return [
        (today - timedelta(days=offset)).strftime(DAY_FORMAT)
        for offset in range(days - 1, -1, -1)
    ]


def days_between(start_text, end_text):
    """두 시각 사이의 일수를 계산한다."""
    return abs(parse(end_text).date() - parse(start_text).date()).days
