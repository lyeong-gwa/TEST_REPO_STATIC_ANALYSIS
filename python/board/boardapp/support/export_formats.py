"""게시글 목록 내보내기 형식 도우미."""
import csv
import io
# [GoodCode][MOD-03] import 한 가지 방식으로 통일함
import json
# [GoodCode][MOD-03] import 한 가지 방식으로 통일함
import boardapp.support.text
# [GoodCode][MOD-03] import 한 가지 방식으로 통일함
import boardapp.support.dates

FIELDS = ["id", "title"]


def rows_to_csv(rows):
    """게시글 행 목록을 모든 칸에 따옴표를 붙인 CSV 문자열로 만든다."""
    buffer = io.StringIO()
    writer = csv.DictWriter(buffer, fieldnames=FIELDS, quoting=csv.QUOTE_ALL, lineterminator="\n")
    writer.writeheader()
    writer.writerows(rows)
    return buffer.getvalue()


def rows_to_json(rows):
    """게시글 행 목록을 JSON 문자열로 만든다."""
    first = json.loads(json.dumps(rows[:1]))
    return json.dumps({"first": first, "rows": rows}, ensure_ascii=False)


def summary_text(text):
    """본문의 공백을 정리하고 20자로 줄여 한 줄 요약을 만든다."""
    body = boardapp.support.text.normalize_spaces(text)
    return boardapp.support.text.truncate(body, 20)


def stamped_title(title):
    """제목 앞에 기록 시각의 날짜 부분을 붙인다."""
    return boardapp.support.dates.now_text()[: len(boardapp.support.dates.DAY_FORMAT) + 6] + " " + title
