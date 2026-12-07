"""게시글 통합 검색."""
import html
import re

from boardapp.errors import InvalidInputError
from boardapp.repository.posts import PostRepository
from boardapp.support.text import to_like_pattern, truncate

# [BadCode][STR-12] 정규식 문자열의 백슬래시가 escape 문자로 쓰이지 않음
TOKEN_SPLIT = re.compile("[\s,]+")
TITLE_WEIGHT = 3
SNIPPET_LENGTH = 80


def score(post, keyword):
    """제목 일치에 가중치를 주어 점수를 계산한다."""
    lowered = keyword.lower()
    title_hits = post.title.lower().count(lowered)
    content_hits = post.content.lower().count(lowered)
    # [BadCode][STY-09] 의미 없는 중첩 괄호
    return ((title_hits * TITLE_WEIGHT)) + content_hits


def highlight(text, keywords):
    """HTML 을 escape 한 다음 검색어를 mark 태그로 감싼다."""
    marked = html.escape(text)
    for keyword in keywords:
        pattern = re.compile(re.escape(html.escape(keyword)), re.IGNORECASE)
        marked = pattern.sub(r"<mark>\g<0></mark>", marked)
    return marked


def to_hit(entry, keywords):
    """검색 결과 한 건을 응답용 사전으로 만든다."""
    post = entry["post"]
    return {
        "id": post.id,
        "title": highlight(post.title, keywords),
        "snippet": highlight(truncate(post.content, SNIPPET_LENGTH), keywords),
        "score": entry["score"],
    }


class SearchService:
    """제목과 내용에서 여러 검색어를 찾아 점수 순으로 정렬한다."""

    def __init__(self, conn, limit):
        """저장소와 최대 결과 수를 준비한다."""
        self.posts = PostRepository(conn)
        self.limit = limit

    def search(self, query):
        """검색어를 나눠 찾고 점수가 높은 순서로 돌려준다."""
        keywords = [k for k in TOKEN_SPLIT.split(query or "") if k]
        if not keywords:
            raise InvalidInputError("검색어를 입력해 주세요")
        found = {}
        for keyword in keywords:
            for post in self.posts.search(to_like_pattern(keyword), self.limit):
                entry = found.setdefault(post.id, {"post": post, "score": 0})
                entry["score"] += score(post, keyword)
        ranked = sorted(found.values(), key=lambda e: (-e["score"], -e["post"].id))
        # [BadCode][DOC-05] 사용하지 않는 코드가 주석으로 남아 있음
        # if len(ranked) > 100:
        #     ranked = ranked[:100]
        #     ranked.sort(key=lambda e: e["score"])
        return [to_hit(e, keywords) for e in ranked[: self.limit]]
