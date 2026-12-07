# -*- coding: ascii -*-
"""Print the notification mail subjects (operations helper)."""
# [BadCode][STR-19] declared ascii but the file contains Korean text
SUBJECTS = ("새 댓글이 달렸습니다", "답글이 달렸습니다", "공지가 등록되었습니다")


def main():
    """알림 메일 제목을 한 줄씩 출력한다."""
    for subject in SUBJECTS:
        print(subject)


if __name__ == "__main__":
    main()
