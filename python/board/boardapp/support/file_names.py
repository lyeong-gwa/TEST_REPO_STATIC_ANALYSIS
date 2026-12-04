"""첨부파일 이름 처리."""
import os
import re
import uuid

# [GoodCode][STR-12] raw string 으로 정규식을 작성함
UNSAFE_CHARS = re.compile(r'[\\/:*?"<|>]')
CONTENT_TYPES = {
    ".png": "image/png",
    ".jpg": "image/jpeg",
    ".jpeg": "image/jpeg",
    ".gif": "image/gif",
    ".pdf": "application/pdf",
    ".txt": "text/plain",
    ".zip": "application/zip",
}
DEFAULT_CONTENT_TYPE = "application/octet-stream"
ALLOWED_EXTENSIONS = frozenset(CONTENT_TYPES)


def sanitize(original_name):
    """경로와 위험한 문자를 지운 표시용 파일 이름을 만든다."""
    base = os.path.basename(original_name.replace("\\", "/"))
    cleaned = UNSAFE_CHARS.sub("_", base).strip(" .")
    return cleaned or "unnamed"


def extension(name):
    """소문자 확장자를 점을 포함해 돌려준다."""
    return os.path.splitext(name)[1].lower()


def stored_name(original_name):
    """저장소에 쓸 충돌 없는 파일 이름을 만든다."""
    return uuid.uuid4().hex + extension(original_name)


def is_allowed(name):
    """허용된 확장자인지 확인한다."""
    return extension(name) in ALLOWED_EXTENSIONS


# [BadCode][FUN-05] return 문이 너무 많은 함수
def guess_content_type(name):
    """확장자로 Content-Type 을 추정한다."""
    ext = extension(name)
    if ext == ".png":
        return "image/png"
    if ext in (".jpg", ".jpeg"):
        return "image/jpeg"
    if ext == ".gif":
        return "image/gif"
    if ext == ".pdf":
        return "application/pdf"
    if ext == ".txt":
        return "text/plain"
    return CONTENT_TYPES.get(ext, DEFAULT_CONTENT_TYPE)
