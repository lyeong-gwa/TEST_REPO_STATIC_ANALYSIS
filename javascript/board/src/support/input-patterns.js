// 게시판 입력값 형식 검사용 정규식 모음

function isNumericPostId(postId) {
  // [GoodCode][REG-01] 한 자리 이상 숫자만 허용하고 전체 문자열을 검사
  return /^[0-9]+$/.test(postId);
}

function isSortKey(sortKey) {
  // [GoodCode][REG-01] 한 글자 이상이며 전체 문자열을 검사
  return /^[a-z_]+$/.test(sortKey);
}

function isSearchKeyword(keyword) {
  // [GoodCode][REG-01] 한 글자 이상이며 전체 문자열을 검사
  return /^[a-z가-힣]+$/i.test(keyword);
}

function hasRepeatedChar(userId) {
  // [GoodCode][REG-02] 캡처 그룹 뒤에 역참조 배치
  return /(.)\1/.test(userId);
}

function hasRepeatedDigit(phone) {
  // [GoodCode][REG-02] 캡처 그룹 뒤에 역참조 배치
  return /(\d)\1/.test(phone);
}

function hasDoubleSpace(title) {
  // [GoodCode][REG-02] 캡처 그룹 뒤에 역참조 배치
  return /(\s)\1/.test(title);
}

function isAllowedNickname(nickname) {
  // [GoodCode][REG-03] 역참조 없이 부정 전방탐색 조건만 사용
  return /^(?!admin)\w+$/.test(nickname);
}

function isPublicPath(path) {
  // [GoodCode][REG-03] 역참조 없이 부정 전방탐색 조건만 사용
  return /^(?!\/private)\/\w+/.test(path);
}

function isSafeTagName(tag) {
  // [GoodCode][REG-03] 역참조 없이 부정 전방탐색 조건만 사용
  return /^(?!script)[a-z]+$/i.test(tag);
}

function isSafeFileName(fileName) {
  // [GoodCode][REG-04] 중복된 문자 제거
  return /^[a-z0-9_A-Z]+$/.test(fileName);
}

function isEmailLike(email) {
  // [GoodCode][REG-04] 중복된 문자 제거
  return /^[a-z0-9.%+-]+@[a-z0-9-]+\.[a-z]+$/i.test(email);
}

function isTagToken(token) {
  // [GoodCode][REG-04] 중복된 문자 제거
  return /^[#a-z0-9가-힣]+$/.test(token);
}

function extractComment(line) {
  // [GoodCode][REG-05] 모든 문자를 의미하는 [\s\S] 사용
  return /^#[\s\S]*/.test(line);
}

function isHashOnly(line) {
  // [GoodCode][REG-05] 모든 문자를 의미하는 [\s\S] 사용
  return /^#[\s\S]*$/.test(line);
}

function hasQuotedPart(text) {
  // [GoodCode][REG-05] 모든 문자를 의미하는 [\s\S] 사용
  return /"[\s\S]*"/.test(text);
}

function hasDuplicatedWord(content) {
  // [GoodCode][REG-06] 존재하는 1번 그룹을 참조
  return /\b(\w+)\s+\1\b/.test(content);
}

function hasRepeatedLine(text) {
  // [GoodCode][REG-06] 존재하는 1번 그룹을 참조
  return /^(.+)\n\1$/m.test(text);
}

function hasEchoedTag(html) {
  // [GoodCode][REG-06] 존재하는 1번 그룹을 참조
  return /<(\w+)>.*<\/\1>/.test(html);
}

function isAdminPath(path) {
  // [GoodCode][REG-07] ^ 를 패턴 맨 앞으로 이동
  return /^\/admin\//.test(path);
}

function isPostDetailPath(path) {
  // [GoodCode][REG-07] ^ 를 패턴 맨 앞으로 이동
  return /^\/posts\/\d+/.test(path);
}

function startsWithNotice(title) {
  // [GoodCode][REG-07] ^ 를 패턴 맨 앞으로 이동
  return /^\[공지\]/.test(title);
}

function isPdfAttachment(fileName) {
  // [GoodCode][REG-08] $ 를 패턴 맨 뒤로 이동
  return /\.pdf$/.test(fileName);
}

function isImageAttachment(fileName) {
  // [GoodCode][REG-08] $ 를 패턴 맨 뒤로 이동
  return /\.(png|jpg)$/.test(fileName);
}

function endsWithQuestion(title) {
  // [GoodCode][REG-08] $ 를 패턴 맨 뒤로 이동
  return /\?$/.test(title);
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
