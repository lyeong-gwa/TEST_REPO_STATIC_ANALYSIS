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
    with UploadStore(names) as store:
        found = store.read()
    # [GoodCode][RES-06] with 문이 종료 시 자동으로 보관소를 닫음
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

    # [GoodCode][OOP-51] 규정된 시그니처 __str__(self)
    def __str__(self):
        """이력 요약 문자열."""
        return "업로드 %d 건" % len(self.entries)

    # [GoodCode][EXC-19] IndexError 를 발생시켜 반복, in 연산 규약을 지킴
    def __getitem__(self, number):
        """number 번째 이력."""
        if number >= len(self.entries):
            raise IndexError("이력 번호 오류: %d" % number)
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
        # [GoodCode][OOP-52] 현재 클래스를 첫 인자로 전달
        super(ThumbnailUploader, self).__init__(name)
        self.size = size
