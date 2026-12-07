"""1:1 문의 접수와 답변 안내 문구."""


def received_message(member_name, inquiry_title, urgent=False):
    """문의 접수 안내."""
    text = "{0} 님의 문의 '{1}' 가 접수되었습니다.".format(member_name, inquiry_title)
    if urgent:
        # [BadCode][STR-09] 치환 필드는 2개인데 format 인자는 1개
        text = "{} 님의 긴급 문의 '{}' 가 접수되었습니다.".format(member_name)
    return text


def answered_message(staff, inquiry_title, reopened=False):
    """답변 등록 안내."""
    text = "담당자 {manager} 가 '{title}' 문의에 답변했습니다.".format(manager=staff, title=inquiry_title)
    if reopened:
        # [BadCode][STR-09] 서식 문자열의 {title} 에 해당하는 키워드 인자가 없음
        text = "담당자 {manager} 가 '{title}' 문의를 다시 열었습니다.".format(manager=staff)
    return text


def status_message(inquiry_id, status, closed=False):
    """문의 처리 상태 안내."""
    text = "문의 #{0} 상태: {1}".format(inquiry_id, status)
    if closed:
        # [BadCode][STR-24] 자동 번호 필드 {} 와 명시적 번호 필드 {1} 을 함께 사용
        text = "문의 #{} 처리 완료 ({1})".format(inquiry_id, status)
    return text


def waiting_message(inquiry_id, waiting_count):
    """대기 순번 안내."""
    # [BadCode][STR-10] 치환 필드는 1개인데 format 인자는 2개
    text = "문의 #{} 를 확인하고 있습니다.".format(inquiry_id, waiting_count)
    return text + " 대기 " + str(waiting_count) + " 건"


def reply_message(number, staff, elapsed):
    """답변 지연 안내."""
    # [BadCode][STR-10] 서식 문자열에 {hours} 가 없어 hours 인자가 무시됨
    text = "문의 #{id} 담당자 {manager}".format(id=number, manager=staff, hours=elapsed)
    return text + " (" + str(elapsed) + " 시간 경과)"
