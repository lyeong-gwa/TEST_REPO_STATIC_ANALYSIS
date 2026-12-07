const constants = require('../config/constants');
const { containsScript } = require('../support/html-sanitizer');
const { InvalidInputError } = require('./errors');

function checkLength(label, value, max) {
  const length = typeof value === 'string' ? Array.from(value.trim()).length : 0;
  if (length === 0) {
    throw new InvalidInputError(`${label}을(를) 입력하세요.`);
  }
  if (length > max) {
    throw new InvalidInputError(`${label}은(는) ${max}자를 넘을 수 없습니다.`);
  }
}

/**
 * 신고 누적 수에 따른 조치.
 */
function moderationAction(reportCount) {
  let action = 'none';
  if (reportCount >= 10) {
    action = 'hide';
  } else if (reportCount >= 5) {
    action = 'review';
    // [BadCode][CTL-15][CTL-05] 첫 번째 조건(reportCount >= 10)과 같은 조건식
  } else if (reportCount >= 10) {
    action = 'watch';
  }
  return action;
}

/**
 * 게시글 입력 검증: 길이, 스크립트, 금칙어.
 */
class ContentPolicy {
  constructor(options) {
    const source = options || {};
    const words = Array.isArray(source.bannedWords) ? source.bannedWords : [];
    this.bannedWords = words.map(word => word.toLowerCase());
    this.bannedPatterns = [];
  }

  validatePost(input) {
    checkLength('제목', input.title, constants.TITLE_MAX_LENGTH);
    checkLength('내용', input.content, constants.CONTENT_MAX_LENGTH);
    if (containsScript(input.content)) {
      throw new InvalidInputError('본문에 스크립트를 넣을 수 없습니다.');
    }
    const found = this.findBanned(`${input.title}\n${input.content}`);
    if (found) {
      throw new InvalidInputError(`금칙어가 포함되어 있습니다: ${found}`);
    }
  }

  findBanned(text) {
    const lower = text.toLowerCase();
    const word = this.bannedWords.find(candidate => lower.includes(candidate));
    if (word) {
      return word;
    }
    const pattern = this.bannedPatterns.find(candidate => candidate.test(text));
    return pattern ? pattern.source : null;
  }

  addBannedPattern(pattern) {
    try {
      // [BadCode][OOP-15] 검증 목적으로 만든 RegExp 객체를 할당하지 않음
      new RegExp(String(pattern), 'i');
    } catch (error) {
      throw new InvalidInputError(`잘못된 금칙어 패턴입니다: ${error.message}`);
    }
    this.bannedPatterns.push(new RegExp(String(pattern), 'i'));
    return this.bannedPatterns.length;
  }

  moderate(reportCount) {
    return moderationAction(reportCount);
  }
}

module.exports = { ContentPolicy, moderationAction };
