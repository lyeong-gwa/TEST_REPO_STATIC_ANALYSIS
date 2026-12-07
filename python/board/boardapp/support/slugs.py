"""게시글 제목을 주소에 쓸 슬러그로 바꾸는 도우미."""
# [GoodCode][MOD-04] 자기 자신 import 를 지우고 같은 파일의 함수를 직접 부름
import re

DASHES = re.compile(r"-+")
UNSAFE = re.compile(r"[^0-9a-z가-힣-]+")


def collapse(text):
    """연속된 하이픈을 하나로 줄이고 앞뒤 하이픈을 지운다."""
    return DASHES.sub("-", text).strip("-")


def slugify(title):
    """제목을 소문자와 하이픈으로 된 슬러그로 바꾼다."""
    cleaned = UNSAFE.sub("-", title.strip().lower())
    return collapse(cleaned)
