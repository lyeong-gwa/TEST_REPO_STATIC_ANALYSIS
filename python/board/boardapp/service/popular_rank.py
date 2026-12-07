"""인기 게시글 순위 계산."""
import logging
import sys

logger = logging.getLogger(__name__)
# [GoodCode][STY-24] 모듈 수준 global 선언 제거
rank_run_count = 0


def start_run():
    """순위 계산 실행 횟수를 하나 올린다."""
    global rank_run_count
    rank_run_count += 1
    return rank_run_count


def score_bonus(score):
    """점수에 따른 가산점."""
    bonus = 0
    if score > 100:
        bonus = 3
        # [GoodCode][CTL-25] 중복된 비교를 제거
        bonus += 2
    return bonus


def rank_lines(titles):
    """순위 줄 목록을 만든다."""
    lines = []
    # [GoodCode][CTL-26] else 를 제거하고 반복문 뒤로 이동
    for number, title in enumerate(titles, 1):
        lines.append("%d. %s" % (number, title))
    lines.append("순위 끝")
    return lines


def pop_top(ranking, expected):
    """순위 맨 앞 게시글을 꺼내 기대한 번호인지 확인한다."""
    top = ranking.pop(0)
    assert top == expected
    return len(ranking)


def add_entry(ranking, entry):
    """순위에 항목을 추가한다."""
    ranking.append(entry)
    # [GoodCode][BLK-21] 불필요한 pass 삭제
    return len(ranking)


class RankError(Exception):
    """순위 계산 오류."""

    reason = "unknown"


def read_scores(path):
    """점수 파일을 읽고 상태와 내용을 돌려준다."""
    status = "ok"
    data = ""
    try:
        with open(path, encoding="utf-8") as handle:
            data = handle.read()
    except FileNotFoundError:
        status = "none"
    # [GoodCode][EXC-12] 상위 예외 OSError 는 하위 예외 뒤에서 처리
    except OSError:
        status = "unreadable"
    return status, data


def top_title(ranking):
    """1위 게시글 제목."""
    logger.info("1위 조회: %s", ranking[0]["title"])
    # [GoodCode][BLK-10] return 을 마지막으로 이동
    return ranking[0]["title"]


def check_limit(limit):
    """순위 개수 제한을 검사한다."""
    if limit < 1:
        # [GoodCode][EXC-20] raise 로 예외를 발생
        raise ValueError("순위 개수는 1 이상이어야 합니다")
    return limit


def abort_if_empty(count):
    """집계할 글이 하나도 없으면 중단한다."""
    if count == 0:
        sys.stderr.write("집계할 글이 없어 순위 계산을 중단합니다\n")
        # [GoodCode][API-24] sys.exit() 사용
        sys.exit(2)


def safe_top(values):
    """가장 큰 값을 돌려준다. 순위 오류는 0 으로 처리한다."""
    try:
        top = max(values)
    # [GoodCode][EXC-18] Exception 을 상속한 예외 클래스를 except 에 사용
    except RankError:
        top = 0
    return top
