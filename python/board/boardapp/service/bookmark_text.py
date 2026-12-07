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
            # [GoodCode][STR-09] title 키워드 인자 추가
            text = "'{title}' 북마크가 {member} 님에 의해 정리되었습니다.".format(member=member_name, title=subject)
        return text

    def summary(self, member_name, count, detail=False):
        """북마크 현황 안내."""
        text = "{0} 님의 북마크는 {1} 건입니다.".format(member_name, count)
        if detail:
            # [GoodCode][STR-24] 명시적 번호 필드로 통일
            text = "{0}: 총 {1} 건 (최근 30일 기준)".format(member_name, count)
        return text

    def limit_notice(self, limit, current):
        """북마크 한도 안내."""
        # [GoodCode][STR-10] 사용하지 않는 인자를 제거
        text = "북마크는 최대 {} 건까지 저장할 수 있습니다.".format(limit)
        return text + " 현재 " + str(current) + " 건"

    def folder_notice(self, folder_name, owner_name, count):
        """북마크 폴더 안내."""
        # [GoodCode][STR-10] 사용하지 않는 키워드 인자를 제거
        text = "폴더 {folder} (소유자 {owner})".format(folder=folder_name, owner=owner_name)
        return text + ", " + str(count) + " 건"
