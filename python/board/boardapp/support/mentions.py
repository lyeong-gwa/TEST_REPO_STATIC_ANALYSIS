"""댓글 본문의 @별명 언급을 찾아 알림 대상으로 바꾸는 도우미."""
# [BadCode][MOD-04] 모듈이 자기 자신을 import 함
import boardapp.support.mentions
import re

MENTION = re.compile(r"@([0-9A-Za-z가-힣_]{2,20})")


def nicknames_in(text):
    """본문에서 언급된 별명 목록을 순서대로 중복 없이 돌려준다."""
    return list(dict.fromkeys(MENTION.findall(text)))


def mention_targets(text, limit):
    """한 번에 알릴 수 있는 만큼만 언급 대상을 돌려준다."""
    return boardapp.support.mentions.nicknames_in(text)[:limit]
