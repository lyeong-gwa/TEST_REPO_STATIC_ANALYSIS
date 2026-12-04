"""pytest 공용 픽스처."""
import pytest

from boardapp import create_app
from boardapp.db import connect, init_schema


@pytest.fixture
def app(tmp_path):
    """임시 sqlite 파일과 업로드 폴더를 쓰는 애플리케이션."""
    settings = {
        "TESTING": True,
        "DATABASE": str(tmp_path / "board.sqlite3"),
        "UPLOAD_DIR": str(tmp_path / "uploads"),
        "INIT_DB": True,
        "SECRET_KEY": "test-secret",
    }
    return create_app(settings)


@pytest.fixture
def client(app):
    """테스트 클라이언트."""
    return app.test_client()


@pytest.fixture
def conn(tmp_path):
    """시드 데이터가 들어 있는 서비스 테스트용 연결."""
    connection = connect(str(tmp_path / "service.sqlite3"))
    init_schema(connection)
    yield connection
    connection.close()
