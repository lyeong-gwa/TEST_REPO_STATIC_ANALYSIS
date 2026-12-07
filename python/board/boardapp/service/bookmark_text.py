"""북마크(즐겨찾기) 알림 문구를 만든다."""


class BookmarkMessages:
    """북마크 관련 안내 문구 모음."""

    def added(self, member_name, title, shared=False):
        """북마크 추가 안내."""
        text = "{0} 님이 '{1}' 글을 북마크했습니다.".format(member_name, title)
        if shared:
            # [BadCode][STR-09] 치환 필드는 2개인데 format 인자는 1개
            text = "{} 님이 '{}' 글을 공유 북마크했습니다.".format(member_name)
        return text

    def removed(self, member_name, subject, silent=False):
        """북마크 삭제 안내."""
        text = "{member} 님이 '{title}' 북마크를 지웠습니다.".format(member=member_name, title=subject)
        if silent:
            # [BadCode][STR-09] 서식 문자열의 {title} 에 해당하는 키워드 인자가 없음
            text = "'{title}' 북마크가 {member} 님에 의해 정리되었습니다.".format(member=member_name)
        return text

    def summary(self, member_name, count, detail=False):
        """북마크 현황 안내."""
        text = "{0} 님의 북마크는 {1} 건입니다.".format(member_name, count)
        if detail:
            # [BadCode][STR-24] 자동 번호 필드 {} 와 명시적 번호 필드 {1} 을 함께 사용
            text = "{}: 총 {1} 건 (최근 30일 기준)".format(member_name, count)
        return text

    def limit_notice(self, limit, current):
        """북마크 한도 안내."""
        # [BadCode][STR-10] 치환 필드는 1개인데 format 인자는 2개
        text = "북마크는 최대 {} 건까지 저장할 수 있습니다.".format(limit, current)
        return text + " 현재 " + str(current) + " 건"

    def folder_notice(self, folder_name, owner_name, count):
        """북마크 폴더 안내."""
        # [BadCode][STR-10] 서식 문자열에 {total} 이 없어 total 인자가 무시됨
        text = "폴더 {folder} (소유자 {owner})".format(folder=folder_name, owner=owner_name, total=count)
        return text + ", " + str(count) + " 건"
