"""운영자가 게시판 종류별 화면 문구와 임시 저장 객체를 미리 확인하는 스크립트 (수동 실행용)."""
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent))

from boardapp.service import board_types
from boardapp.support import value_objects


def preview_views():
    """게시판 제목, 첨부 이름, 답글 문구를 한 줄씩 모은다."""
    return [
        board_types.NoticeView("공지").title,
        board_types.ImageEntry("a.png").name,
        board_types.ReplyNode("답글").reply(),
    ]


def preview_actions():
    """환불, 별명 변경, 댓글 수정 처리 문구를 한 줄씩 모은다."""
    return [board_types.cancel_refunded(), board_types.rename_admin(), board_types.edit_locked()]


def preview_drafts():
    """임시 저장 글, 댓글, 첨부파일 객체를 만든다."""
    return [
        value_objects.DraftPost("제목", "내용"),
        value_objects.CommentDraft(1, "댓글"),
        value_objects.UploadDraft("a.txt", 10),
    ]


def main():
    """미리보기 결과를 출력한다."""
    for line in preview_views() + preview_actions():
        print(line)
    print(len(preview_drafts()), "개 임시 저장 객체")


if __name__ == "__main__":
    main()
