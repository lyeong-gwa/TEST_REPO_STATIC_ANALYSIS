// 게시글 상태 코드 (DB 의 posts.status 와 같은 한 글자 코드)
const PostStatus = Object.freeze({
  DRAFT: 'D',
  PUBLISHED: 'P',
  HIDDEN: 'H',
  DELETED: 'X'
});

// 허용되는 상태 전이
const TRANSITIONS = Object.freeze({
  D: ['P', 'X'],
  P: ['H', 'X'],
  H: ['P', 'X'],
  X: []
});

function statusLabel(code) {
  switch (code) {
    case PostStatus.DRAFT:
      return '임시저장';
    case PostStatus.PUBLISHED:
      return '게시';
    case PostStatus.HIDDEN:
      return '숨김';
    case PostStatus.DELETED:
      return '삭제';
    // [GoodCode][CTL-03] default 를 모든 case 뒤(마지막)에 배치
    default:
      return '알 수 없음';
  }
}

/**
 * 검색 순위 가중치. 게시 상태 글이 가장 높다.
 */
function statusWeight(code) {
  let weight;
  switch (code) {
    case PostStatus.PUBLISHED:
      weight = 3;
      break;
    case PostStatus.DRAFT:
      // [GoodCode][BLK-11] break 로 끝내 이 대입이 덮어써지지 않음
      weight = 1;
      break;
    // [GoodCode][CTL-11][CTL-16] 빠졌던 case 키워드를 붙여 정상 case 라벨로 사용
    case PostStatus.HIDDEN:
      weight = 2;
      break;
    default:
      weight = 0;
      break;
  }
  return weight;
}

function isVisible(code) {
  return code === PostStatus.PUBLISHED;
}

function canTransition(from, to) {
  const allowed = TRANSITIONS[from] || [];
  return allowed.includes(to);
}

module.exports = { PostStatus, statusLabel, statusWeight, isVisible, canTransition };
