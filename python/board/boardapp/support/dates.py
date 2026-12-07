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
    # [BadCode][CTL-15] if 와 elif 의 조건이 같아 두 번째 분기는 실행되지 않음
    if seconds < 60:
        label = "방금 전"
    # [BadCode][CTL-25] 앞 분기에서 이미 검사한 조건을 다시 검사함
    elif seconds < 60:
        # [BadCode][BLK-10] 앞 분기에서 이미 걸러져 실행될 수 없는 문장
        label = "1분 전"
    elif seconds < 3600:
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
