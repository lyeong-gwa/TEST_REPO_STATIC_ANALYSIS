# -*- coding: ascii -*-
"""Print the admin menu labels (operations helper)."""
# [BadCode][STR-19] declared ascii but the file contains Korean text
MENU = {"stats": "통계", "audit": "감사 로그", "reports": "게시글 현황"}


def main():
    """관리자 메뉴 이름을 한 줄씩 출력한다."""
    for key in sorted(MENU):
        print(key, MENU[key])


if __name__ == "__main__":
    main()
