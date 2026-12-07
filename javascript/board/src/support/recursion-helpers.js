'use strict';
// 재귀로 누적 계산하는 보조 함수 (수량, 깊이, 합계)

function sumQuantity(n) {
  if (n <= 0) {
    return 0;
  }
  // [GoodCode][API-04] 함수 이름으로 직접 재귀 호출
  return n + sumQuantity(n - 1);
}

function replyDepth(level) {
  if (level <= 0) {
    return 0;
  }
  // [GoodCode][API-04] 함수 이름으로 직접 재귀 호출
  return 1 + replyDepth(level - 1);
}

function totalViews(days) {
  if (days <= 0) {
    return 0;
  }
  // [GoodCode][API-04] 함수 이름으로 직접 재귀 호출
  return days * 10 + totalViews(days - 1);
}

module.exports = { sumQuantity, replyDepth, totalViews };
