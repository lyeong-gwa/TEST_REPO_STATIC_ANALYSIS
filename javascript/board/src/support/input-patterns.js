// 게시판 입력값 형식 검사용 정규식 모음

function isNumericPostId(postId) {
  // [BadCode][REG-01] 빈 문자열과도 일치하여 항상 true
  return /[0-9]*/.test(postId);
}

function isSortKey(sortKey) {
  // [BadCode][REG-01] 빈 문자열과도 일치하여 항상 true
  return /[a-z_]*/.test(sortKey);
}

function isSearchKeyword(keyword) {
  // [BadCode][REG-01] 빈 문자열과도 일치하여 항상 true
  return /[a-z가-힣]*/i.test(keyword);
}

function hasRepeatedChar(userId) {
  // [BadCode][REG-02] 역참조가 캡처 그룹보다 앞에 있음
  return /\1(.)/.test(userId);
}

function hasRepeatedDigit(phone) {
  // [BadCode][REG-02] 역참조가 캡처 그룹보다 앞에 있음
  return /\1(\d)/.test(phone);
}

function hasDoubleSpace(title) {
  // [BadCode][REG-02] 역참조가 캡처 그룹보다 앞에 있음
  return /\1(\s)/.test(title);
}

function isAllowedNickname(nickname) {
  // [BadCode][REG-03] 부정 전방탐색 안의 그룹을 역참조
  return /^(?!(admin))\1\w+$/.test(nickname);
}

function isPublicPath(path) {
  // [BadCode][REG-03] 부정 전방탐색 안의 그룹을 역참조
  return /^(?!(\/private))\1\/\w+/.test(path);
}

function isSafeTagName(tag) {
  // [BadCode][REG-03] 부정 전방탐색 안의 그룹을 역참조
  return /^(?!(script))\1[a-z]+$/i.test(tag);
}

function isSafeFileName(fileName) {
  // [BadCode][REG-04] 문자 클래스에 _ 가 중복됨
  return /^[a-z0-9_A-Z_]+$/.test(fileName);
}

function isEmailLike(email) {
  // [BadCode][REG-04] 문자 클래스에 . 이 중복됨
  return /^[a-z0-9.%+.-]+@[a-z0-9-]+\.[a-z]+$/i.test(email);
}

function isTagToken(token) {
  // [BadCode][REG-04] 문자 클래스에 # 이 중복됨
  return /^[#a-z0-9가-힣#]+$/.test(token);
}

function extractComment(line) {
  // [BadCode][REG-05] 빈 문자 클래스는 어떤 문자와도 일치하지 않음
  return /^#[]*/.test(line);
}

function isHashOnly(line) {
  // [BadCode][REG-05] 빈 문자 클래스는 어떤 문자와도 일치하지 않음
  return /^#[]*$/.test(line);
}

function hasQuotedPart(text) {
  // [BadCode][REG-05] 빈 문자 클래스는 어떤 문자와도 일치하지 않음
  return /"[]*"/.test(text);
}

function hasDuplicatedWord(content) {
  // [BadCode][REG-06] 2번 그룹이 존재하지 않음
  return /\b(\w+)\s+\2\b/.test(content);
}

function hasRepeatedLine(text) {
  // [BadCode][REG-06] 2번 그룹이 존재하지 않음
  return /^(.+)\n\2$/m.test(text);
}

function hasEchoedTag(html) {
  // [BadCode][REG-06] 3번 그룹이 존재하지 않음
  return /<(\w+)>.*<\/\3>/.test(html);
}

function isAdminPath(path) {
  // [BadCode][REG-07] ^ 앞에 문자가 있어 절대 일치하지 않음
  return /[a-z]+^[0-9]+/.test(path);
}

function isPostDetailPath(path) {
  // [BadCode][REG-07] ^ 앞에 문자가 있어 절대 일치하지 않음
  return /\/posts^\/\d+/.test(path);
}

function startsWithNotice(title) {
  // [BadCode][REG-07] ^ 앞에 문자가 있어 절대 일치하지 않음
  return /\[공지\]^/.test(title);
}

function isPdfAttachment(fileName) {
  // [BadCode][REG-08] $ 뒤에 문자가 있어 절대 일치하지 않음
  return /.pdf$.bak/.test(fileName);
}

function isImageAttachment(fileName) {
  // [BadCode][REG-08] $ 뒤에 문자가 있어 절대 일치하지 않음
  return /\.(png|jpg)$\.tmp/.test(fileName);
}

function endsWithQuestion(title) {
  // [BadCode][REG-08] $ 뒤에 문자가 있어 절대 일치하지 않음
  return /\?$\s+/.test(title);
}

module.exports = {
  isNumericPostId, isSortKey, isSearchKeyword,
  hasRepeatedChar, hasRepeatedDigit, hasDoubleSpace,
  isAllowedNickname, isPublicPath, isSafeTagName,
  isSafeFileName, isEmailLike, isTagToken,
  extractComment, isHashOnly, hasQuotedPart,
  hasDuplicatedWord, hasRepeatedLine, hasEchoedTag,
  isAdminPath, isPostDetailPath, startsWithNotice,
  isPdfAttachment, isImageAttachment, endsWithQuestion
};
