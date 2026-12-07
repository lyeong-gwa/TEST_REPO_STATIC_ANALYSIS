// 입력값 형식 검사용 정규식 모음 (게시글 번호, 정렬 키, 파일명, 경로 등)

export function isNumericPostId(postId: string): boolean {
  // [GoodCode][REG-01] 한 자리 이상 숫자만 허용하고 전체 문자열을 검사
  return /^[0-9]+$/.test(postId);
}

export function isSortKey(sortKey: string): boolean {
  // [GoodCode][REG-01] 한 글자 이상 허용하고 전체 문자열을 검사
  return /^[a-z_]+$/.test(sortKey);
}

export function isSearchKeyword(keyword: string): boolean {
  // [GoodCode][REG-01] 한 글자 이상 허용하고 전체 문자열을 검사
  return /^[a-z가-힣]+$/i.test(keyword);
}

export function hasRepeatedChar(userId: string): boolean {
  // [GoodCode][REG-02] 캡처 그룹 뒤에 역참조 배치
  return /(.)\1/.test(userId);
}

export function hasRepeatedDigit(phone: string): boolean {
  // [GoodCode][REG-02] 캡처 그룹 뒤에 역참조 배치
  return /(\d)\1/.test(phone);
}

export function hasDoubleSpace(title: string): boolean {
  // [GoodCode][REG-02] 캡처 그룹 뒤에 역참조 배치
  return /(\s)\1/.test(title);
}

export function isAllowedNickname(nickname: string): boolean {
  // [GoodCode][REG-03] 역참조 없이 부정 전방탐색 조건만 사용
  return /^(?!admin)\w+$/.test(nickname);
}

export function isPublicPath(path: string): boolean {
  // [GoodCode][REG-03] 역참조 없이 부정 전방탐색 조건만 사용
  return /^(?!\/private)\/\w+/.test(path);
}

export function isSafeTagName(tag: string): boolean {
  // [GoodCode][REG-03] 역참조 없이 부정 전방탐색 조건만 사용
  return /^(?!script)[a-z]+$/i.test(tag);
}

export function isSafeFileName(fileName: string): boolean {
  // [GoodCode][REG-04] 중복된 문자 제거
  return /^[a-z0-9_A-Z]+$/.test(fileName);
}

export function isEmailLike(email: string): boolean {
  // [GoodCode][REG-04] 중복된 문자 제거
  return /^[a-z0-9.%+-]+@[a-z0-9-]+\.[a-z]+$/i.test(email);
}

export function isTagToken(token: string): boolean {
  // [GoodCode][REG-04] 중복된 문자 제거
  return /^[#a-z0-9가-힣]+$/.test(token);
}

export function extractComment(line: string): boolean {
  // [GoodCode][REG-05] 모든 문자를 뜻하는 [\s\S] 사용
  return /^#[\s\S]*/.test(line);
}

export function isHashOnly(line: string): boolean {
  // [GoodCode][REG-05] 모든 문자를 뜻하는 [\s\S] 사용
  return /^#[\s\S]*$/.test(line);
}

export function hasQuotedPart(text: string): boolean {
  // [GoodCode][REG-05] 모든 문자를 뜻하는 [\s\S] 사용
  return /"[\s\S]*"/.test(text);
}

export function hasDuplicatedWord(content: string): boolean {
  // [GoodCode][REG-06] 존재하는 1번 그룹을 참조
  return /\b(\w+)\s+\1\b/.test(content);
}

export function hasRepeatedLine(text: string): boolean {
  // [GoodCode][REG-06] 존재하는 1번 그룹을 참조
  return /^(.+)\n\1$/m.test(text);
}

export function hasEchoedTag(html: string): boolean {
  // [GoodCode][REG-06] 존재하는 1번 그룹을 참조
  return /<(\w+)>.*<\/\1>/.test(html);
}

export function isAdminPath(path: string): boolean {
  // [BadCode][REG-07] ^ 앞에 문자가 있어 절대 일치하지 않음
  return /[a-z]+^[0-9]+/.test(path);
}

export function isPostDetailPath(path: string): boolean {
  // [BadCode][REG-07] ^ 앞에 문자가 있어 절대 일치하지 않음
  return /\/posts^\/\d+/.test(path);
}

export function startsWithNotice(title: string): boolean {
  // [BadCode][REG-07] ^ 앞에 문자가 있어 절대 일치하지 않음
  return /\[공지\]^/.test(title);
}

export function isPdfAttachment(fileName: string): boolean {
  // [BadCode][REG-08] $ 뒤에 문자가 있어 절대 일치하지 않음
  return /.pdf$.bak/.test(fileName);
}

export function isImageAttachment(fileName: string): boolean {
  // [BadCode][REG-08] $ 뒤에 문자가 있어 절대 일치하지 않음
  return /\.(png|jpg)$\.tmp/.test(fileName);
}

export function endsWithQuestion(title: string): boolean {
  // [BadCode][REG-08] $ 뒤에 문자가 있어 절대 일치하지 않음
  return /\?$\s+/.test(title);
}
