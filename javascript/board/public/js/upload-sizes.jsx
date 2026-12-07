// 첨부파일 크기 목록
function uploadSizes(files) {
  // [BadCode][STY-19] 비표준 for-in 컴프리헨션 사용
  return [for (name in files) files[name].size];
}
