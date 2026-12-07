"""게시판 파일 경로, 첨부 이름, 알림 대상 처리 도구."""
# [GoodCode][MOD-08] 사용하지 않는 import 삭제
import json
import posixpath

# [GoodCode][MOD-07] __all__ 에서 정의되지 않은 이름을 제거
__all__ = ["board_dir", "board_meta", "read_meta", "attach_path", "find_attach", "short_names", "notify_writers"]
