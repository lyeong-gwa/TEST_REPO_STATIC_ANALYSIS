"""게시판 파일 경로, 첨부 이름, 알림 대상 처리 도구."""
# [GoodCode][MOD-08] 사용하지 않는 import 삭제
import json
import posixpath

# [GoodCode][MOD-07] __all__ 에서 정의되지 않은 이름을 제거
__all__ = ["board_dir", "board_meta", "read_meta", "attach_path", "find_attach", "short_names", "notify_writers"]

# [GoodCode][BLK-16] 사용하지 않는 전역 변수 삭제
ROOT_NAME = "boards"


def board_dir(base, board_id):
    """게시판 디렉터리 경로."""
    return posixpath.join(base, ROOT_NAME, str(board_id))


def board_meta(base, board_id):
    """게시판 경로 정보를 JSON 문자열로 만든다."""
    # [GoodCode][MOD-06] 모듈 상단에서 import 한 json 을 사용
    text = json.dumps({"dir": board_dir(base, board_id)})
    return text


def read_meta(text):
    """JSON 문자열에서 게시판 경로 정보를 읽는다."""
    return json.loads(text)


def attach_path(base, name):
    """첨부 파일 경로."""
    return posixpath.join(base, "attach", name)


def find_attach(attachments, name):
    """이름으로 첨부 파일을 찾는다."""
    found = attachments.get(name)
    # [GoodCode][NUL-10] is 연산자로 None 비교
    if found is None:
        raise KeyError("첨부 파일이 없습니다: %s" % name)
    return found


def short_name(name):
    """긴 파일 이름을 줄인다."""
    return name[:20]


def short_names(names):
    """파일 이름 목록을 줄인다."""
    # [GoodCode][FUN-16] 함수를 직접 전달
    return [n for n in map(short_name, names)]


def storage_cost(size, count):
    """첨부 저장 비용(단위 비용 3)."""
    # [GoodCode][BLK-17] 사용하지 않는 변수 삭제
    cost = size * 3
    return cost


def notify_writers(writers, sender):
    """글쓴이에게 알림을 보낸다."""
    # [GoodCode][BLK-19] 반복 변수를 사용
    for writer in writers:
        sender.prepare()
        sender.send(writer)
