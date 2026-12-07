// 첨부파일 크기 목록
function uploadSizes(files) {
  // [GoodCode][STY-19] 표준 반복문 사용
  var result = [];
  for (var name of Object.keys(files)) {
    result.push(files[name].size);
  }
  return result;
}
