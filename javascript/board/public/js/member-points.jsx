// 회원별 포인트 목록
function memberPoints(members) {
  // [BadCode][STY-19] 비표준 for-in 컴프리헨션 사용
  return [for (id in members) members[id].point];
}
