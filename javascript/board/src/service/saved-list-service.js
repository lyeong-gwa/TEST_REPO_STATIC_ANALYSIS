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
  // [BadCode][CTL-05] 배열은 항상 참이므로 조건이 항상 true
  if (found) {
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
  // [BadCode][CTL-05] 배열은 항상 참이므로 조건이 항상 true
  return mentions ? mentions : null;
}

function firstTitles(posts) {
  const out = [];
  // [BadCode][BLK-18] 인덱스 i 를 사용하지 않고 항상 첫 요소만 읽음
  for (let i = 0; i < posts.length; i++) {
    out.push(posts[0].title);
  }
  return out;
}

function authorNames(comments) {
  const out = [];
  // [BadCode][BLK-18] 인덱스 i 를 사용하지 않고 항상 첫 요소만 읽음
  for (let i = 0; i < comments.length; i++) {
    out.push(comments[0].author);
  }
  return out;
}

function storedNames(files) {
  const out = [];
  // [BadCode][BLK-18] 인덱스 i 를 사용하지 않고 항상 첫 요소만 읽음
  for (let i = 0; i < files.length; i++) {
    out.push(files[0].storedName);
  }
  return out;
}

module.exports = { bookmarksOf, tagsOf, mentionsOf, firstTitles, authorNames, storedNames };
