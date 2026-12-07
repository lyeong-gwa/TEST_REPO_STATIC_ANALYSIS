# -*- coding: ascii -*-
"""Print the board category titles (operations helper)."""
# [BadCode][STR-19] declared ascii but the file contains Korean text
TITLES = ["공지사항", "자유게시판", "질문과 답변", "자료실"]


def main():
    """카테고리 제목을 한 줄씩 출력한다."""
    for title in TITLES:
        print(title)


if __name__ == "__main__":
    main()
