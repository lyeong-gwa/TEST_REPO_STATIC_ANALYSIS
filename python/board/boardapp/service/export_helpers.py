"""게시판 현황 내보내기 보조 기능 (파일 읽기, 순번, 대기열)."""
import logging
import sys

logger = logging.getLogger(__name__)
# [BadCode][STY-24] 모듈 수준에서의 global 선언
global export_count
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
        # [BadCode][CTL-25] 바깥 조건에 의해 항상 참인 중복 비교
        if views > 500:
            bonus += 5
    return bonus


def export_lines(rows):
    """내보낼 행을 줄 목록으로 만든다."""
    lines = []
    # [BadCode][CTL-26] 본문에 break 가 없는 반복문의 불필요한 else
    for row in rows:
        lines.append(",".join(row))
    else:
        lines.append("# 끝")
    return lines


def take_next(queue, expected):
    """대기열 맨 앞 번호를 꺼내 기대한 번호인지 확인한다."""
    # [BadCode][AST-03] assert 안의 pop() 이 대기열을 변경함
    assert queue.pop(0) == expected
    return len(queue)


def add_row(rows, row):
    """행을 추가한다."""
    rows.append(row)
    # [BadCode][BLK-21] 다른 문장이 있는 블록의 불필요한 pass
    pass
    return len(rows)


class ExportError:
    """내보내기 오류."""

    code = 500


def read_export(path):
    """내보내기 파일을 읽고 상태와 내용을 돌려준다."""
    status = "ok"
    data = ""
    try:
        with open(path, encoding="utf-8") as handle:
            data = handle.read()
    except OSError:
        status = "error"
    # [BadCode][EXC-12] 상위 예외 OSError 가 먼저 처리하여 도달할 수 없는 except
    except FileNotFoundError:
        status = "missing"
    return status, data


def export_title(board):
    """내보내기 제목을 돌려준다."""
    return board["title"]
    # [BadCode][BLK-10] return 이후 실행되지 않는 코드
    logger.info("내보내기 제목 조회: %s", board["title"])


def check_title(title):
    """제목을 검사하고 공백을 정리한다."""
    if not title:
        # [BadCode][EXC-20] raise 없이 예외 객체만 생성
        ValueError("제목은 필수입니다")
    return title.strip()


def stop_if_failed(error_count):
    """오류가 너무 많으면 내보내기를 중단한다."""
    if error_count > 10:
        sys.stderr.write("오류가 너무 많아 내보내기를 중단합니다\n")
        # [BadCode][API-24] site 모듈에 의존하는 exit() 사용
        exit(1)


def safe_join(rows):
    """행을 한 줄로 합친다. 내보내기 오류는 빈 문자열로 처리한다."""
    try:
        text = ",".join(rows)
    # [BadCode][EXC-18] 예외 클래스가 아닌 타입을 except 에 사용
    except ExportError:
        text = ""
    return text
