// 첨부 파일 정보 변환 (목록 표시, 용량 합계, 일괄 처리 요약)
const constants = require('../config/constants');
const { extensionOf } = require('./file-names');

const UPLOAD_LIMITS = {
  // [GoodCode][COL-17] 중복 속성 제거
  maxFiles: 5,
  maxBytes: constants.ATTACHMENT_MAX_BYTES
};
