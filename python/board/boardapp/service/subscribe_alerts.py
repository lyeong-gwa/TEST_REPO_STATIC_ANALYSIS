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
    # [GoodCode][CTL-26] else 를 제거하고 반복문 뒤로 이동
    for title in titles:
        lines.append("- " + title)
    lines.append("요약 끝")
    return lines


def next_subscriber(pending, expected):
    """발송 대기 목록 맨 앞 회원을 꺼내 기대한 회원인지 확인한다."""
    # [GoodCode][AST-03] 부작용이 있는 호출을 assert 밖으로 분리
    member = pending.pop(0)
    assert member == expected
    return len(pending)


def add_subscriber(subscribers, member_id):
    """구독자를 추가한다."""
    subscribers.add(member_id)
    # [GoodCode][BLK-21] 불필요한 pass 삭제
    return len(subscribers)


class SubscribeError(Exception):
    """구독 처리 오류."""

    retry = False


def read_subscribers(path):
    """구독자 파일을 읽고 상태와 내용을 돌려준다."""
    status = "ok"
    data = ""
    try:
        with open(path, encoding="utf-8") as handle:
            data = handle.read()
    except FileNotFoundError:
        status = "empty"
    # [GoodCode][EXC-12] 상위 예외 OSError 는 하위 예외 뒤에서 처리
    except OSError:
        status = "failed"
    return status, data


def first_subscriber(subscribers):
    """첫 구독자 이름."""
    logger.info("첫 구독자 조회: %s", subscribers[0]["name"])
    # [GoodCode][BLK-10] return 을 마지막으로 이동
    return subscribers[0]["name"]


def check_member(member_id):
    """구독 회원 번호를 검사한다."""
    if member_id <= 0:
        # [GoodCode][EXC-20] raise 로 예외를 발생
        raise ValueError("회원 번호가 올바르지 않습니다")
    return member_id


def stop_if_blocked(blocked):
    """차단된 회원이면 발송을 중단한다."""
    if blocked:
        sys.stderr.write("차단된 회원이라 알림 발송을 중단합니다\n")
        # [GoodCode][API-24] sys.exit() 사용
        sys.exit(3)


def safe_count(values):
    """구독 건수를 센다. 구독 오류는 0 으로 처리한다."""
    try:
        total = len(values)
    # [GoodCode][EXC-18] Exception 을 상속한 예외 클래스를 except 에 사용
    except SubscribeError:
        total = 0
    return total
