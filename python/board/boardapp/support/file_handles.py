"""업로드 임시 파일과 텍스트 첨부파일 읽기."""


class UploadSpool:
    """업로드 도중 쓰는 임시 파일을 열어 두는 객체."""

    def __init__(self, path):
        """임시 파일을 연다."""
        self.handle = open(path, "rb")

    def size(self):
        """임시 파일의 바이트 수를 센다."""
        return len(self.handle.read())

    def close(self):
        """임시 파일을 닫는다."""
        self.handle.close()

    def __del__(self):
        """객체가 사라질 때 파일이 열려 있으면 닫는다."""
        self.close()


class ThumbnailCache:
    """썸네일 원본을 열어 두는 객체."""

    def __init__(self, path):
        """원본 파일을 연다."""
        self.source = open(path, "rb")

    def head(self):
        """원본의 앞 4바이트를 읽는다."""
        return self.source.read(4)

    def release(self):
        """원본 파일을 닫는다."""
        self.source.close()

    def __del__(self):
        """객체가 사라질 때 원본을 놓아 준다."""
        self.release()


class ExportBuffer:
    """내보내기 결과를 쓰는 파일을 열어 두는 객체."""

    def __init__(self, path):
        """내보내기 파일을 연다."""
        self.out = open(path, "wb")

    def write(self, data):
        """내보내기 파일에 바이트를 쓴다."""
        return self.out.write(data)

    def finish(self):
        """내보내기 파일을 닫는다."""
        self.out.close()

    def __del__(self):
        """객체가 사라질 때 파일을 마무리한다."""
        self.finish()


def discard_spool(spool):
    """사용이 끝난 임시 파일을 정리한다."""
    # [GoodCode][API-22] 일반 메서드로 자원을 정리함
    spool.close()


def discard_thumbnail(cache):
    """사용이 끝난 썸네일 원본을 정리한다."""
    # [GoodCode][API-22] 일반 메서드로 자원을 정리함
    cache.release()


def discard_export(buffer):
    """내보내기를 마친 파일을 정리한다."""
    # [GoodCode][API-22] 일반 메서드로 자원을 정리함
    buffer.finish()


def read_text_attachment(path):
    """텍스트 첨부파일 전체를 읽는다."""
    # [GoodCode][RES-02] with 문으로 열어 자동으로 닫음
    with open(path, "r", encoding="utf-8") as f:
        data = f.read()
    return data


def count_lines(path):
    """텍스트 첨부파일의 줄 수를 센다."""
    # [GoodCode][RES-02] with 문으로 열어 자동으로 닫음
    with open(path, "r", encoding="utf-8") as f:
        total = len(f.readlines())
    return total


def first_line(path):
    """텍스트 첨부파일의 첫 줄을 읽는다."""
    # [GoodCode][RES-02] with 문으로 열어 자동으로 닫음
    with open(path, "r", encoding="utf-8") as f:
        line = f.readline()
    return line
