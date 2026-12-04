"""첨부파일 서비스 테스트."""
import pytest

from boardapp.errors import ForbiddenError, InvalidInputError
from boardapp.service.attachments import AttachmentService
from tests.helpers import FakeUpload, member_by_login


def make_service(conn, tmp_path):
    """임시 폴더를 쓰는 첨부파일 서비스를 만든다."""
    folder = tmp_path / "files"
    folder.mkdir()
    return AttachmentService(conn, folder, 1024)


def test_store_and_delete(conn, tmp_path):
    """저장한 파일은 경로에 있고 삭제하면 사라진다."""
    service = make_service(conn, tmp_path)
    owner = member_by_login(conn, "user1")
    saved = service.store(owner, 2, FakeUpload(filename="../메모.txt", data=b"hello"))
    assert saved.original_name == "메모.txt"
    assert saved.content_type == "text/plain"
    path = service.path_of(saved)
    assert path.read_bytes() == b"hello"
    assert [a.id for a in service.list_for_post(2)] == [saved.id]
    service.delete(owner, saved.id)
    assert not path.exists()


def test_store_rejects(conn, tmp_path):
    """허용되지 않은 확장자, 크기 초과, 남의 글은 거부한다."""
    service = make_service(conn, tmp_path)
    owner = member_by_login(conn, "user1")
    with pytest.raises(InvalidInputError):
        service.store(owner, 2, FakeUpload(filename="run.exe", data=b"x"))
    with pytest.raises(InvalidInputError):
        service.store(owner, 2, FakeUpload(filename="big.txt", data=b"x" * 2048))
    with pytest.raises(ForbiddenError):
        service.store(member_by_login(conn, "user2"), 2, FakeUpload(filename="a.txt", data=b"x"))


def test_orphan_files(conn, tmp_path):
    """DB 에 없는 파일만 고아 파일로 찾는다."""
    service = make_service(conn, tmp_path)
    saved = service.store(member_by_login(conn, "user1"), 2, FakeUpload(filename="a.png", data=b"png"))
    service.upload_dir.joinpath("left-over.bin").write_bytes(b"x")
    assert service.orphan_files() == ["left-over.bin"]
    assert saved.stored_name not in service.orphan_files()
