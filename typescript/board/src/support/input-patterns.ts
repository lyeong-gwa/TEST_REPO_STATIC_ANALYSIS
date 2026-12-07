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
  // [BadCode][REG-02] 역참조가 캡처 그룹보다 앞에 있음
  return /\1(.)/.test(userId);
}

export function hasRepeatedDigit(phone: string): boolean {
  // [BadCode][REG-02] 역참조가 캡처 그룹보다 앞에 있음
  return /\1(\d)/.test(phone);
}

export function hasDoubleSpace(title: string): boolean {
  // [BadCode][REG-02] 역참조가 캡처 그룹보다 앞에 있음
  return /\1(\s)/.test(title);
}

export function isAllowedNickname(nickname: string): boolean {
  // [BadCode][REG-03] 부정 전방탐색 안의 그룹을 역참조
  return /^(?!(admin))\1\w+$/.test(nickname);
}

export function isPublicPath(path: string): boolean {
  // [BadCode][REG-03] 부정 전방탐색 안의 그룹을 역참조
  return /^(?!(\/private))\1\/\w+/.test(path);
}

export function isSafeTagName(tag: string): boolean {
  // [BadCode][REG-03] 부정 전방탐색 안의 그룹을 역참조
  return /^(?!(script))\1[a-z]+$/i.test(tag);
}

export function isSafeFileName(fileName: string): boolean {
  // [BadCode][REG-04] 문자 클래스에 _ 가 중복됨
  return /^[a-z0-9_A-Z_]+$/.test(fileName);
}

export function isEmailLike(email: string): boolean {
  // [BadCode][REG-04] 문자 클래스에 . 이 중복됨
  return /^[a-z0-9.%+.-]+@[a-z0-9-]+\.[a-z]+$/i.test(email);
}

export function isTagToken(token: string): boolean {
  // [BadCode][REG-04] 문자 클래스에 # 이 중복됨
  return /^[#a-z0-9가-힣#]+$/.test(token);
}

export function extractComment(line: string): boolean {
  // [BadCode][REG-05] 빈 문자 클래스는 어떤 문자와도 일치하지 않음
  return /^#[]*/.test(line);
}

export function isHashOnly(line: string): boolean {
  // [BadCode][REG-05] 빈 문자 클래스는 어떤 문자와도 일치하지 않음
  return /^#[]*$/.test(line);
}

export function hasQuotedPart(text: string): boolean {
  // [BadCode][REG-05] 빈 문자 클래스는 어떤 문자와도 일치하지 않음
  return /"[]*"/.test(text);
}

export function hasDuplicatedWord(content: string): boolean {
  // [BadCode][REG-06] 2번 그룹이 존재하지 않음
  return /\b(\w+)\s+\2\b/.test(content);
}

export function hasRepeatedLine(text: string): boolean {
  // [BadCode][REG-06] 2번 그룹이 존재하지 않음
  return /^(.+)\n\2$/m.test(text);
}

export function hasEchoedTag(html: string): boolean {
  // [BadCode][REG-06] 3번 그룹이 존재하지 않음
  return /<(\w+)>.*<\/\3>/.test(html);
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
