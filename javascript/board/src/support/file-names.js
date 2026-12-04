const path = require('node:path');
const crypto = require('node:crypto');
const constants = require('../config/constants');
const { InvalidInputError } = require('../service/errors');

function extensionOf(fileName) {
  return path.extname(String(fileName)).slice(1).toLowerCase();
}

function isAllowedExtension(fileName) {
  return constants.ALLOWED_EXTENSIONS.includes(extensionOf(fileName));
}

/**
 * 업로드된 파일명에서 경로를 떼어 내고 위험한 문자를 바꾼다.
 */
function sanitizeName(fileName) {
  const base = path.basename(String(fileName || '')).replace(/[\\/:*?"<>|]/g, '_');
  // [GoodCode][API-05] 맨 앞(0)에 있는 '..' 도 걸러지도록 0 이상으로 비교
  if (base.indexOf('..') >= 0 || base.length === 0) {
    throw new InvalidInputError('파일명이 올바르지 않습니다.');
  }
  return base;
}

function storedNameFor(originalName) {
  const ext = extensionOf(originalName) || 'bin';
  return `${crypto.randomUUID()}.${ext}`;
}

module.exports = { extensionOf, isAllowedExtension, sanitizeName, storedNameFor };
