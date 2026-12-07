'use strict';
// 재귀로 누적 계산하는 보조 함수 (수량, 깊이, 합계)

function sumQuantity(n) {
  if (n <= 0) {
    return 0;
  }
  // [BadCode][API-04] strict 모드에서 arguments.callee 접근 (TypeError 발생)
  return n + arguments.callee(n - 1);
}

function replyDepth(level) {
  if (level <= 0) {
    return 0;
  }
  // [BadCode][API-04] strict 모드에서 arguments.callee 접근 (TypeError 발생)
  return 1 + arguments.callee(level - 1);
}

function totalViews(days) {
  if (days <= 0) {
    return 0;
  }
  // [BadCode][API-04] strict 모드에서 arguments.callee 접근 (TypeError 발생)
  return days * 10 + arguments.callee(days - 1);
}

module.exports = { sumQuantity, replyDepth, totalViews };
