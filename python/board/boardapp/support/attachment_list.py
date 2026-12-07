"""첨부 목록 보조: 이름 모으기, 조회, 형식 문자열, 안내 문구."""
from types import SimpleNamespace


def attachment_list_names(single):
    """첨부 이름을 한 건 또는 여러 건으로 돌려준다."""
    names = ["a.txt", "b.txt"]
    if single:
        names = ["a.txt"]
    return names


def attachment_list_listing(single):
    """첨부 이름을 한 줄씩 목록으로 만든다."""
    names = attachment_list_names(single)
    listing = []
    # [GoodCode][TYP-17] 위에서 항상 리스트만 돌려주므로 항목 단위로만 반복됨
    for name in names:
        listing.append(name)
    return listing


def attachment_list_handlers(rows):
    """첨부 항목마다 값을 돌려주는 처리기를 만든다."""
    handlers = []
    for row in rows: