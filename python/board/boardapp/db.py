"""SQLite 연결과 스키마 초기화."""
import sqlite3
from pathlib import Path

from flask import current_app, g

SQL_DIR = Path(__file__).resolve().parent / "sql"


def connect(database):
    """행을 이름으로 읽을 수 있는 새 연결을 만든다."""
    conn = sqlite3.connect(database)
    conn.row_factory = sqlite3.Row
    conn.execute("PRAGMA foreign_keys = ON")
    return conn


def get_db():
    """요청 범위에서 하나의 연결을 재사용한다."""
    if "db" not in g:
        g.db = connect(current_app.config["DATABASE"])
    return g.db


def close_db(error=None):
    """요청이 끝나면 연결을 닫는다."""
    conn = g.pop("db", None)
    if conn is not None:
        conn.close()
    return error


def init_schema(conn, with_seed=True):
    """스키마를 다시 만들고 필요하면 기본 데이터를 넣는다."""
    conn.executescript(SQL_DIR.joinpath("schema.sql").read_text(encoding="utf-8"))
    if with_seed:
        conn.executescript(SQL_DIR.joinpath("data.sql").read_text(encoding="utf-8"))
    conn.commit()


def prepare_storage(app):
    """데이터베이스 파일과 업로드 폴더를 준비한다."""
    Path(app.config["UPLOAD_DIR"]).mkdir(parents=True, exist_ok=True)
    database = Path(app.config["DATABASE"])
    database.parent.mkdir(parents=True, exist_ok=True)
    if app.config["INIT_DB"] or not database.exists():
        conn = connect(str(database))
        try:
            init_schema(conn)
        finally:
            conn.close()
