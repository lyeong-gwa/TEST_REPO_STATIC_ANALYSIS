// 첨부 파일 정보 변환 (목록 표시, 용량 합계, 일괄 처리 요약)
const constants = require('../config/constants');
const { extensionOf } = require('./file-names');

const UPLOAD_LIMITS = {
  // [GoodCode][COL-17] 중복 속성 제거
  maxFiles: 5,
  maxBytes: constants.ATTACHMENT_MAX_BYTES
};

// [GoodCode][FUN-01] 매개변수명을 서로 다르게 지정
function describeUpload(fileName, size, storedName) {
  return { name: fileName, stored: storedName, size: size, extension: extensionOf(fileName) };
}

function sumSizes(uploads) {
  var total = 0, index = 0;
  for (index = 0; index < uploads.length; index++) {
    total += uploads[index].size;
  }
  return total;
}

function formatSize(bytes) {
  let text = '';
  {