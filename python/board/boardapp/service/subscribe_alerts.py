"""게시판 구독과 구독 알림 발송 보조 기능."""
import logging
import sys

logger = logging.getLogger(__name__)
# [BadCode][STY-24] 모듈 수준에서의 global 선언
global notify_count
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
        # [BadCode][CTL-25] 바깥 조건에 의해 항상 참인 중복 비교
        if days < 30:
            badge += "!"
    return badge


def digest_lines(titles):
    """구독 요약 줄 목록을 만든다."""
    lines = []
    # [BadCode][CTL-26] 본문에 break 가 없는 반복문의 불필요한 else
    for title in titles:
        lines.append("- " + title)
    else:
        lines.append("요약 끝")
    return lines


def next_subscriber(pending, expected):
    """발송 대기 목록 맨 앞 회원을 꺼내 기대한 회원인지 확인한다."""
    # [BadCode][AST-03] assert 안의 pop() 이 발송 대기 목록을 변경함
    assert pending.pop(0) == expected
    return len(pending)


def add_subscriber(subscribers, member_id):
    """구독자를 추가한다."""
    subscribers.add(member_id)
    # [BadCode][BLK-21] 다른 문장이 있는 블록의 불필요한 pass
    pass
    return len(subscribers)


class SubscribeError:
    """구독 처리 오류."""

    retry = False


def read_subscribers(path):
    """구독자 파일을 읽고 상태와 내용을 돌려준다."""
    status = "ok"
    data = ""
    try:
        with open(path, encoding="utf-8") as handle:
            data = handle.read()
    except OSError:
        status = "failed"
    # [BadCode][EXC-12] 상위 예외 OSError 가 먼저 처리하여 도달할 수 없는 except
    except FileNotFoundError:
        status = "empty"
    return status, data


def first_subscriber(subscribers):
    """첫 구독자 이름."""
    return subscribers[0]["name"]
    # [BadCode][BLK-10] return 이후 실행되지 않는 코드
    logger.info("첫 구독자 조회: %s", subscribers[0]["name"])


def check_member(member_id):
    """구독 회원 번호를 검사한다."""
    if member_id <= 0:
        # [BadCode][EXC-20] raise 없이 예외 객체만 생성
        ValueError("회원 번호가 올바르지 않습니다")
    return member_id


def stop_if_blocked(blocked):
    """차단된 회원이면 발송을 중단한다."""
    if blocked:
        sys.stderr.write("차단된 회원이라 알림 발송을 중단합니다\n")
        # [BadCode][API-24] site 모듈에 의존하는 exit() 사용
        exit(3)


def safe_count(values):
    """구독 건수를 센다. 구독 오류는 0 으로 처리한다."""
    try:
        total = len(values)
    # [BadCode][EXC-18] 예외 클래스가 아닌 타입을 except 에 사용
    except SubscribeError:
        total = 0
    return total
