"""예전 방식으로 작성된 게시판 요약 도구."""


def show_summary(board_id, total):
    """게시글이 있으면 게시판 번호를 출력한다."""
    # [GoodCode][STY-25] 콜론 추가
    if total > 0:
        print(board_id)
