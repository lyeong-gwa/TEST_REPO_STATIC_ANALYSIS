"""애플리케이션 기본 설정값."""
import os
from pathlib import Path

BASE_DIR = Path(__file__).resolve().parent.parent
INSTANCE_DIR = BASE_DIR / "instance"


class DefaultConfig:
    """환경 변수로 덮어쓸 수 있는 기본 설정."""

    SECRET_KEY = os.environ.get("BOARD_SECRET_KEY", "dev-only-secret-key")
    DATABASE = os.environ.get("BOARD_DATABASE", str(INSTANCE_DIR / "board.sqlite3"))
    UPLOAD_DIR = os.environ.get("BOARD_UPLOAD_DIR", str(INSTANCE_DIR / "uploads"))
    INIT_DB = os.environ.get("BOARD_INIT_DB", "1") == "1"
    MAX_ATTACHMENT_BYTES = 5 * 1024 * 1024
    PAGE_SIZE = 10
    ADMIN_ALLOWED_NETWORKS = ("127.0.0.0/8", "10.0.0.0/8", "192.168.0.0/16")
    BLOCKED_WORDS = ("광고", "도박", "불법대출")
    SEARCH_LIMIT = 20
