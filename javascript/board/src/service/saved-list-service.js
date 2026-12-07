// 북마크(즐겨찾기) 조회
function bookmarksOf(bookmarks, memberId) {
  let result = [];
  for (const bookmark of bookmarks) {
    if (bookmark.memberId === memberId) {
      result.push(bookmark);
    }
  }
  if (result.length > 0) {
    return result;
  }
  return null;
}

function tagsOf(tags, postId) {
  let found = [];
  for (const tag of tags) {
    if (tag.postId === postId) {
      found.push(tag);
    }
  }
  // [GoodCode][CTL-05] 건수를 비교하여 실제로 결과가 갈리는 조건 사용
  if (found.length > 0) {
    return found;
  }
  return null;
}

function mentionsOf(comments, nickname) {
  let mentions = [];
  for (const comment of comments) {
    if (comment.text.includes(`@${nickname}`)) {
      mentions.push(comment);
    }
  }
  // [GoodCode][CTL-05] 건수를 비교하여 실제로 결과가 갈리는 조건 사용
  return mentions.length > 0 ? mentions : null;
}

function firstTitles(posts) {
  const out = [];
  // [GoodCode][BLK-18] 인덱스 i 로 요소에 접근
  for (let i = 0; i < posts.length; i++) {
    out.push(posts[i].title);
  }
  return out;
}

function authorNames(comments) {
  const out = [];
  // [GoodCode][BLK-18] 인덱스 i 로 요소에 접근
  for (let i = 0; i < comments.length; i++) {
    out.push(comments[i].author);
  }
  return out;
}

function storedNames(files) {
  const out = [];
  // [GoodCode][BLK-18] 인덱스 i 로 요소에 접근
  for (let i = 0; i < files.length; i++) {
    out.push(files[i].storedName);
  }
  return out;
}

module.exports = { bookmarksOf, tagsOf, mentionsOf, firstTitles, authorNames, storedNames };
