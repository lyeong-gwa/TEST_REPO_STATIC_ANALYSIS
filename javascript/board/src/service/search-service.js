const { isVisible, statusWeight } = require('../domain/post-status');
const { normalizeWhitespace, truncate, countOccurrences } = require('../support/text-utils');
const { highlight } = require('../support/keyword-highlighter');
const { parsePageQuery } = require('../support/paging');
const { InvalidInputError } = require('./errors');

const SNIPPET_LENGTH = 80;

function scorePost(post, keyword) {
  const lowerKeyword = keyword.toLowerCase();
  let score = 0;
  // [GoodCode][API-05] 제목 맨 앞(0)에서 찾은 경우도 포함하도록 0 이상으로 비교
  if (post.title.toLowerCase().indexOf(lowerKeyword) >= 0) {
    score += 10;
  }
  score += countOccurrences(post.content.toLowerCase(), lowerKeyword);
  if (post.tags.includes(lowerKeyword)) {
    score += 5;
  }
  return score;
}

function compareHits(a, b) {
  return b.score - a.score || b.post.id - a.post.id;
}

/**
 * 게시된 글의 제목, 본문, 태그에서 검색어를 찾는다.
 */
class SearchService {
  constructor(postRepository) {
    this.posts = postRepository;
  }

  search(rawKeyword, query) {
    const keyword = normalizeWhitespace(String(rawKeyword || ''));
    if (keyword.length < 2) {
      throw new InvalidInputError('검색어는 2자 이상 입력하세요.');
    }
    const paging = parsePageQuery(query);
    const candidates = this.posts.findAll(post => isVisible(post.status));
    const hits = [];
    // [GoodCode][FUN-02] 루프 안에서 함수를 선언하지 않음 (가중치는 statusWeight 직접 호출)
    for (const post of candidates) {
      const relevance = scorePost(post, keyword);
      if (relevance > 0) {
        hits.push({
          post,
          score: relevance + statusWeight(post.status),
          snippet: highlight(truncate(post.content, SNIPPET_LENGTH), keyword)
        });
      }
    }
    hits.sort(compareHits);
    // [GoodCode][STY-09] 불필요한 괄호 없이 계산
    const end = paging.offset + paging.size;
    return {
      keyword,
      page: paging.page,
      size: paging.size,
      total: hits.length,
      items: hits.slice(paging.offset, end)
    };
  }
}

module.exports = { SearchService, scorePost };
