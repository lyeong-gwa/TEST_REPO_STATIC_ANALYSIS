"""댓글 본문의 @별명 언급을 찾아 알림 대상으로 바꾸는 도우미."""
# [GoodCode][MOD-04] 자기 자신 import 를 지우고 같은 파일의 함수를 직접 부름
import re

MENTION = re.compile(r"@([0-9A-Za-z가-힣_]{2,20})")


def nicknames_in(text):
    """본문에서 언급된 별명 목록을 순서대로 중복 없이 돌려준다."""
    return list(dict.fromkeys(MENTION.findall(text)))


def mention_targets(text, limit):
    """한 번에 알릴 수 있는 만큼만 언급 대상을 돌려준다."""
    return nicknames_in(text)[:limit]
