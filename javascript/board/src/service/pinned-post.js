// 상단 고정 글 (공지 고정, 만료 판단, 표시 순서)
const DAY_MS = 86400000;

class PinnedItem {
  constructor(postId, title) {
    this.postId = postId;
    this.title = title;
  }
}

class NoticePin extends PinnedItem {
  // [GoodCode][OOP-27] super() 를 먼저 호출
  constructor(postId, title, expiresAt) {
    super(postId, title);
    this.expiresAt = expiresAt;
  }
}

function pinNotice(post, expiresAt) {
  // [GoodCode][API-20] new 로 호출
  return new NoticePin(post.id, post.title, expiresAt);
}
