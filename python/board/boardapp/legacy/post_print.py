"""예전 방식으로 작성된 게시글 출력 도구."""


def show_posts(posts):
    """게시글 제목을 하나씩 출력한다."""
    # [GoodCode][STY-25] 콜론 추가
    for post in posts:
        print(post)
