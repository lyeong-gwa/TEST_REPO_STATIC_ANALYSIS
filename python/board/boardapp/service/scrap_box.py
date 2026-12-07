"""게시글 스크랩 보관함."""
import logging

logger = logging.getLogger(__name__)


class ScrapBox:
    """스크랩 보관함. with 문으로 열고 닫을 수 있다."""

    def __init__(self, items):
        """스크랩 항목 목록을 받는다."""
        self.items = items
        self.opened = True

    def __enter__(self):
        """with 진입."""
        return self

    def __exit__(self, exc_type, exc, tb):
        """with 종료 시 보관함을 닫는다."""
        self.close()

    def read(self):
        """스크랩 항목을 읽는다."""
        return sorted(self.items)

    def close(self):
        """보관함을 닫는다."""
        self.opened = False


def load_scraps(items):
    """스크랩 목록을 불러온다."""
    with ScrapBox(items) as box:
        loaded = box.read()
    # [GoodCode][RES-06] with 문이 종료 시 자동으로 보관함을 닫음
    logger.info("스크랩 목록 로드: %d 건", len(loaded))
    return loaded


class ScrapList:
    """스크랩한 게시글 번호 목록."""

    def __init__(self, post_ids):
        """게시글 번호 목록을 받는다."""
        self.post_ids = post_ids

    def first(self):
        """가장 먼저 스크랩한 게시글 번호."""
        return self.post_ids[0] if self.post_ids else None

    # [GoodCode][OOP-51] 규정된 시그니처 __contains__(self, item)
    def __contains__(self, item):
        """게시글이 스크랩되어 있는지."""
        return item in self.post_ids
