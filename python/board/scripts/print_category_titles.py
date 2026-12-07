# -*- coding: utf-8 -*-
"""Print the board category titles (operations helper)."""
# [GoodCode][STR-19] declared utf-8 like the file content
TITLES = ["공지사항", "자유게시판", "질문과 답변", "자료실"]


def main():
    """카테고리 제목을 한 줄씩 출력한다."""
    for title in TITLES:
        print(title)


if __name__ == "__main__":
    main()
