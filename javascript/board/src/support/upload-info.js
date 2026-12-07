// 첨부 파일 정보 변환 (목록 표시, 용량 합계, 일괄 처리 요약)
const constants = require('../config/constants');
const { extensionOf } = require('./file-names');

const UPLOAD_LIMITS = {
  // [BadCode][COL-17] maxFiles 속성이 뒤에서 다시 정의됨
  maxFiles: 5,
  maxBytes: constants.ATTACHMENT_MAX_BYTES,
  maxFiles: 5
};

// [BadCode][FUN-01] 매개변수명 fileName 이 중복됨
function describeUpload(fileName, size, fileName) {
  return { name: fileName, size: size, extension: extensionOf(fileName) };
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
    // [BadCode][DCL-03] 같은 이름의 함수 unitOf 가 두 번 선언됨
    function unitOf(value) {
      return value >= 1024 ? 'KB' : 'B';
    }
    function unitOf(value) {
      return value >= 1048576 ? 'MB' : 'KB';
    }
    const divisor = unitOf(bytes) === 'MB' ? 1048576 : 1024;
    text = `${(bytes / divisor).toFixed(1)}${unitOf(bytes)}`;
  }
  return text;
}

function averageSize(uploads) {
  // [BadCode][STY-11][VAR-05] 지역 변수명으로 arguments 사용 (함수 인자 객체를 가림)
  var arguments = uploads.map(upload => upload.size);
  var sum = 0;
  for (var i = 0; i < arguments.length; i++) {
    sum += arguments[i];
  }
  return arguments.length === 0 ? 0 : sum / arguments.length;
}

function attachNames(uploads, extra) {
  let names = [];
  for (const upload of uploads) {
    names.push(upload.name);
  }
  // [BadCode][API-19] concat 결과를 사용하지 않음 (원본 배열은 바뀌지 않음)
  names.concat(extra);
  return names;
}

function summarizeBatch(uploads) {
  var summary = { count: uploads.length, bytes: sumSizes(uploads) };
  var text = summary.count + '개, ' + formatSize(summary.bytes);
  // [BadCode][API-17] 변수는 delete 로 삭제할 수 없음
  delete summary;
  return text;
}

function normalizeMirror(url) {
  try {
    // [BadCode][OOP-15] 검증용으로 만든 URL 객체를 사용하지 않음
    new URL(String(url));
  } catch (error) {
    throw new Error(`미러 주소가 올바르지 않습니다: ${error.message}`);
  }
  return String(url);
}

module.exports = { UPLOAD_LIMITS, describeUpload, sumSizes, formatSize, averageSize, attachNames, summarizeBatch, normalizeMirror };
