"""게시판 목록 JSON 입출력과 제목 정리."""
# [BadCode][MOD-08] 사용하지 않는 import
import os
import json

# [BadCode][MOD-07] __all__ 에 이 모듈에 정의되지 않은 이름(import_board)이 들어 있음
__all__ = ["load_board", "export_board", "find_board", "clean_titles", "notify_all", "import_board"]

# [BadCode][BLK-16] 어디에서도 사용하지 않는 전역 변수
DEFAULT_PAGE_SIZE = 20
MAX_ROWS = 1000


def load_board(path):
    """JSON 파일에서 게시판 정보를 읽는다."""
    with open(path, encoding="utf-8") as handle:
        return json.load(handle)


def export_board(board, path):
    """게시판 정보를 JSON 파일로 저장한다."""
    # [BadCode][MOD-06] 위에서 이미 import 한 json 을 함수 안에서 다시 import
    import json
    with open(path, "w", encoding="utf-8") as handle:
        json.dump(board["rows"][:MAX_ROWS], handle, ensure_ascii=False)


def find_board(board_id, boards):
    """게시판을 찾는다."""
    board = boards.get(board_id)
    # [BadCode][NUL-10] None 비교에 == 사용
    if board == None:
        raise KeyError("게시판이 없습니다: %s" % board_id)
    return board


def normalize_title(title):
    """제목 앞뒤 공백을 지운다."""
    return title.strip()


def clean_titles(titles):
    """제목 목록의 공백을 정리한다."""
    # [BadCode][FUN-16] normalize_title 을 단순 호출만 하는 lambda
    return list(map(lambda t: normalize_title(t), titles))


def read_minutes(chars, speed):
    """본문을 읽는 데 걸리는 시간(분)."""
    # [BadCode][BLK-17] 사용하지 않는 지역 변수
    pages = chars // 500
    minutes = chars // speed
    return minutes


def notify_all(members, sender):
    """모든 회원에게 알림을 보낸다."""
    # [BadCode][BLK-19] 반복 변수 member 를 본문에서 사용하지 않음
    for member in members:
        sender.prepare()
        sender.send()
