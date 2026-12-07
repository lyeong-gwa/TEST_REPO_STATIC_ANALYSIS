"""게시판 현황 내보내기 보조 기능 (파일 읽기, 순번, 대기열)."""
import logging
import sys

logger = logging.getLogger(__name__)
# [GoodCode][STY-24] 모듈 수준 global 선언 제거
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
        # [GoodCode][CTL-25] 중복된 비교를 제거
        bonus += 5
    return bonus


def export_lines(rows):
    """내보낼 행을 줄 목록으로 만든다."""
    lines = []
    # [GoodCode][CTL-26] else 를 제거하고 반복문 뒤로 이동
    for row in rows:
        lines.append(",".join(row))
    lines.append("# 끝")
    return lines


def take_next(queue, expected):
    """대기열 맨 앞 번호를 꺼내 기대한 번호인지 확인한다."""
    # [GoodCode][AST-03] 부작용이 있는 호출을 assert 밖으로 분리
    taken = queue.pop(0)
    assert taken == expected
    return len(queue)


def add_row(rows, row):
    """행을 추가한다."""
    rows.append(row)
    # [GoodCode][BLK-21] 불필요한 pass 삭제
    return len(rows)


class ExportError(Exception):
    """내보내기 오류."""

    code = 500


def read_export(path):
    """내보내기 파일을 읽고 상태와 내용을 돌려준다."""
    status = "ok"
    data = ""
    try:
        with open(path, encoding="utf-8") as handle:
            data = handle.read()
    except FileNotFoundError:
        status = "missing"
    # [GoodCode][EXC-12] 상위 예외 OSError 는 하위 예외 뒤에서 처리
    except OSError:
        status = "error"
    return status, data


def export_title(board):
    """내보내기 제목을 돌려준다."""
    logger.info("내보내기 제목 조회: %s", board["title"])
    # [GoodCode][BLK-10] return 을 마지막으로 이동
    return board["title"]


def check_title(title):
    """제목을 검사하고 공백을 정리한다."""
    if not title:
        # [GoodCode][EXC-20] raise 로 예외를 발생
        raise ValueError("제목은 필수입니다")
    return title.strip()


def stop_if_failed(error_count):
    """오류가 너무 많으면 내보내기를 중단한다."""
    if error_count > 10:
        sys.stderr.write("오류가 너무 많아 내보내기를 중단합니다\n")
        # [GoodCode][API-24] sys.exit() 사용
        sys.exit(1)


def safe_join(rows):
    """행을 한 줄로 합친다. 내보내기 오류는 빈 문자열로 처리한다."""
    try:
        text = ",".join(rows)
    # [GoodCode][EXC-18] Exception 을 상속한 예외 클래스를 except 에 사용
    except ExportError:
        text = ""
    return text
