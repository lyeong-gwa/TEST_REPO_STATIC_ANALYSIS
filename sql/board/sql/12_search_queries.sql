-- 검색 쿼리 모음 (SearchService)

-- name: searchByKeyword (제목/본문)
SELECT p.id, p.title, m.nickname AS author_nickname, p.created_at
FROM posts AS p
JOIN members AS m ON m.id = p.author_id
WHERE p.status = 'P'
  AND (p.title ILIKE '%spring%' OR p.content ILIKE '%spring%')
ORDER BY p.created_at DESC
LIMIT 20;

-- name: searchByTag
SELECT p.id, p.title, p.tags
FROM posts AS p
WHERE p.status = 'P'
  AND 'spring' = ANY (string_to_array(p.tags, ','))
ORDER BY p.created_at DESC;

-- name: searchByAuthorNickname
SELECT p.id, p.title, p.created_at
FROM posts AS p
WHERE p.status = 'P'
  AND p.author_id IN (SELECT m.id FROM members AS m WHERE m.nickname = '김철수')
ORDER BY p.created_at DESC;

-- name: popularKeywords (최근 30일, 2회 이상 검색된 키워드)
-- [GoodCode][SQL-07] 집계 서브쿼리에 별칭(recent) 지정
SELECT recent.keyword, recent.hits
FROM (SELECT l.keyword, COUNT(l.id) AS hits
      FROM search_logs AS l
      WHERE l.searched_at >= now() - INTERVAL '30 days'
      GROUP BY l.keyword) AS recent
WHERE recent.hits >= 2
ORDER BY recent.hits DESC, recent.keyword;

-- name: recentKeywordsOfMember (내 최근 검색어)
SELECT l.keyword, MAX(l.searched_at) AS last_searched_at
FROM search_logs AS l
WHERE l.member_id = 2
GROUP BY l.keyword
ORDER BY MAX(l.searched_at) DESC
LIMIT 10;
