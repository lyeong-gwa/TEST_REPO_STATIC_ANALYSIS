"""회원 아이디, 게시글 번호, 첨부 파일명 등 입력 형식 검사."""
import re

# [GoodCode][REG-09] 단어 경계는 문자 집합 밖에서 사용
TITLE_WORD = re.compile(r"\b\w+\b")