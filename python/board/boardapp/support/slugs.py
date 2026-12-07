"""게시글 제목을 주소에 쓸 슬러그로 바꾸는 도우미."""
# [BadCode][MOD-04] 모듈이 자기 자신을 import 함
import boardapp.support.slugs
import re

DASHES = re.compile(r"-+")
UNSAFE = re.compile(r"[^0-9a-z가-힣-]+")


def collapse(text):
    """연속된 하이픈을 하나로 줄이고 앞뒤 하이픈을 지운다."""
    return DASHES.sub("-", text).strip("-")


def slugify(title):
    """제목을 소문자와 하이픈으로 된 슬러그로 바꾼다."""
    cleaned = UNSAFE.sub("-", title.strip().lower())
    return boardapp.support.slugs.collapse(cleaned)
