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
    // [GoodCode][DCL-03] 함수를 한 번만 선언
    function unitOf(value) {
      return value >= 1048576 ? 'MB' : 'KB';
    }
    const divisor = unitOf(bytes) === 'MB' ? 1048576 : 1024;
    text = `${(bytes / divisor).toFixed(1)}${unitOf(bytes)}`;
  }
  return text;
}

function averageSize(uploads) {
  // [GoodCode][STY-11][VAR-05] 다른 변수명 사용
  var sizes = uploads.map(upload => upload.size);
  var sum = 0;
  for (var i = 0; i < sizes.length; i++) {
    sum += sizes[i];
  }
  return sizes.length === 0 ? 0 : sum / sizes.length;
}

function attachNames(uploads, extra) {
  let names = [];
  for (const upload of uploads) {
    names.push(upload.name);
  }
  // [GoodCode][API-19] 결과를 변수에 저장
  names = names.concat(extra);
  return names;
}

function summarizeBatch(uploads) {
  var summary = { count: uploads.length, bytes: sumSizes(uploads) };
  var text = summary.count + '개, ' + formatSize(summary.bytes);
  // [GoodCode][API-17] 객체의 속성만 delete 로 삭제
  delete summary.bytes;
  return text;
}

function normalizeMirror(url) {
  let parsed;
  try {
    // [GoodCode][OOP-15] 생성한 URL 객체를 변수에 담아 사용
    parsed = new URL(String(url));
  } catch (error) {
    throw new Error(`미러 주소가 올바르지 않습니다: ${error.message}`);
  }
  return parsed.href;
}

module.exports = { UPLOAD_LIMITS, describeUpload, sumSizes, formatSize, averageSize, attachNames, summarizeBatch, normalizeMirror };
