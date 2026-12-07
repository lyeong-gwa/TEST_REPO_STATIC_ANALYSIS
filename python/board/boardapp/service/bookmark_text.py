"""북마크(즐겨찾기) 알림 문구를 만든다."""


class BookmarkMessages:
    """북마크 관련 안내 문구 모음."""

    def added(self, member_name, title, shared=False):
        """북마크 추가 안내."""
        text = "{0} 님이 '{1}' 글을 북마크했습니다.".format(member_name, title)
        if shared:
            # [GoodCode][STR-09] 필드 수만큼 인자 전달
            text = "{} 님이 '{}' 글을 공유 북마크했습니다.".format(member_name, title)
        return text

    def removed(self, member_name, subject, silent=False):
        """북마크 삭제 안내."""
        text = "{member} 님이 '{title}' 북마크를 지웠습니다.".format(member=member_name, title=subject)
        if silent: