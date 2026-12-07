"""게시판 목록 JSON 입출력과 제목 정리."""
# [GoodCode][MOD-08] 사용하지 않는 import 삭제
import json

# [GoodCode][MOD-07] __all__ 에서 정의되지 않은 이름을 제거
__all__ = ["load_board", "export_board", "find_board", "clean_titles", "notify_all"]

# [GoodCode][BLK-16] 사용하지 않는 전역 변수 삭제
MAX_ROWS = 1000


def load_board(path):
    """JSON 파일에서 게시판 정보를 읽는다."""
    with open(path, encoding="utf-8") as handle:
        return json.load(handle)


def export_board(board, path):
    """게시판 정보를 JSON 파일로 저장한다."""
    # [GoodCode][MOD-06] 모듈 상단에서 import 한 json 을 사용
    with open(path, "w", encoding="utf-8") as handle:
        json.dump(board["rows"][:MAX_ROWS], handle, ensure_ascii=False)


def find_board(board_id, boards):
    """게시판을 찾는다."""
    board = boards.get(board_id)
    # [GoodCode][NUL-10] is 연산자로 None 비교
    if board is None:
        raise KeyError("게시판이 없습니다: %s" % board_id)
    return board


def normalize_title(title):
    """제목 앞뒤 공백을 지운다."""
    return title.strip()


def clean_titles(titles):
    """제목 목록의 공백을 정리한다."""
    # [GoodCode][FUN-16] 함수를 직접 전달
    return list(map(normalize_title, titles))


def read_minutes(chars, speed):
    """본문을 읽는 데 걸리는 시간(분)."""
    # [GoodCode][BLK-17] 사용하지 않는 변수 삭제
    minutes = chars // speed
    return minutes


def notify_all(members, sender):
    """모든 회원에게 알림을 보낸다."""
    # [GoodCode][BLK-19] 반복 변수를 사용
    for member in members:
        sender.prepare()
        sender.send(member)
