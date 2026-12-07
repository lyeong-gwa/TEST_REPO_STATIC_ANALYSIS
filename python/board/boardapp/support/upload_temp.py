"""업로드 임시 보관소와 업로드 이력."""
import logging

logger = logging.getLogger(__name__)


class UploadStore:
    """업로드 임시 보관소. with 문으로 열고 닫을 수 있다."""

    def __init__(self, names):
        """보관 중인 파일 이름 목록을 받는다."""
        self.names = names
        self.opened = True

    def __enter__(self):
        """with 진입."""
        return self

    def __exit__(self, exc_type, exc, tb):
        """with 종료 시 보관소를 닫는다."""
        self.close()

    def read(self):
        """보관 중인 파일 이름을 읽는다."""
        return [name.lower() for name in self.names]

    def close(self):
        """보관소를 닫는다."""
        self.opened = False


def list_uploads(names):
    """임시 보관 파일 이름 목록."""
    store = UploadStore(names)
    try:
        found = store.read()
    finally:
        # [BadCode][RES-06] 컨텍스트 매니저를 finally 에서 close() 로 정리
        store.close()
    logger.info("임시 보관 파일: %d 건", len(found))
    return found


class UploadLog:
    """업로드 이력."""

    def __init__(self, entries):
        """이력 항목을 받는다."""
        self.entries = entries

    def latest(self):
        """가장 최근 이력."""
        return self.entries[-1] if self.entries else None

    # [BadCode][OOP-51] __str__ 은 self 만 받아야 하는데 매개변수가 더 있음
    def __str__(self, width):
        """이력 요약 문자열."""
        return "업로드 %d 건" % len(self.entries)

    # [BadCode][EXC-19] __getitem__ 에서 LookupError 계열이 아닌 ValueError 를 발생
    def __getitem__(self, number):
        """number 번째 이력."""
        if number >= len(self.entries):
            raise ValueError("이력 번호 오류: %d" % number)
        return self.entries[number]


class Uploader:
    """업로드를 수행하는 주체."""

    def __init__(self, name):
        """이름을 받는다."""
        self.name = name


class ImageUploader(Uploader):
    """이미지 업로더."""

    def kind(self):
        """업로드 종류."""
        return "image:" + self.name


class ThumbnailUploader(ImageUploader):
    """썸네일 업로더."""

    def __init__(self, name, size):
        """이름과 썸네일 크기를 받는다."""
        # [BadCode][OOP-52] super() 의 첫 인자가 현재 클래스(ThumbnailUploader)가 아님
        super(ImageUploader, self).__init__(name)
        self.size = size
