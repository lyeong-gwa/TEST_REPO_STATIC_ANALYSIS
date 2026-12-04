"""게시판 Flask 애플리케이션 팩토리."""
from flask import Flask

from boardapp import db
from boardapp.config import DefaultConfig
from boardapp.web import register_blueprints, register_error_handlers


def create_app(overrides=None):
    """기본 설정에 덮어쓸 값을 반영해 애플리케이션을 만든다."""
    app = Flask(__name__)
    app.config.from_object(DefaultConfig)
    if overrides:
        app.config.update(overrides)
    app.teardown_appcontext(db.close_db)
    register_blueprints(app)
    register_error_handlers(app)
    db.prepare_storage(app)
    return app
