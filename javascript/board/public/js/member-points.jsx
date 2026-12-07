// 회원별 포인트 목록
function memberPoints(members) {
  // [GoodCode][STY-19] 표준 반복문 사용
  var result = [];
  for (var id of Object.keys(members)) {
    result.push(members[id].point);
  }
  return result;
}
