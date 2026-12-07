"""게시판 파일 경로, 첨부 이름, 알림 대상 처리 도구."""
# [BadCode][MOD-08] 사용하지 않는 import
import fnmatch
import json
import posixpath

# [BadCode][MOD-07] __all__ 에 이 모듈에 정의되지 않은 이름(remove_dir)이 들어 있음
__all__ = ["board_dir", "board_meta", "read_meta", "attach_path", "find_attach", "short_names", "notify_writers", "remove_dir"]

# [BadCode][BLK-16] 어디에서도 사용하지 않는 전역 변수
ATTACH_LIMIT = 10
ROOT_NAME = "boards"


def board_dir(base, board_id):
    """게시판 디렉터리 경로."""
    return posixpath.join(base, ROOT_NAME, str(board_id))


def board_meta(base, board_id):
    """게시판 경로 정보를 JSON 문자열로 만든다."""
    # [BadCode][MOD-06] 위에서 이미 import 한 json 을 함수 안에서 다시 import
    import json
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
    # [BadCode][NUL-10] None 비교에 == 사용
    if found == None:
        raise KeyError("첨부 파일이 없습니다: %s" % name)
    return found


def short_name(name):
    """긴 파일 이름을 줄인다."""
    return name[:20]


def short_names(names):
    """파일 이름 목록을 줄인다."""
    # [BadCode][FUN-16] short_name 을 단순 호출만 하는 lambda
    return [n for n in map(lambda x: short_name(x), names)]


def storage_cost(size, count):
    """첨부 저장 비용(단위 비용 3)."""
    # [BadCode][BLK-17] 사용하지 않는 지역 변수
    average = size // count
    cost = size * 3
    return cost


def notify_writers(writers, sender):
    """글쓴이에게 알림을 보낸다."""
    # [BadCode][BLK-19] 반복 변수 writer 를 본문에서 사용하지 않음
    for writer in writers:
        sender.prepare()
        sender.send()
