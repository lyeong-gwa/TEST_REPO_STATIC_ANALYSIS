export type ReplyMode = 'ALL' | 'MEMBER' | 'NONE';

export const DEFAULT_OPTIONS = {
  // [BadCode][COL-17] title 속성이 뒤에서 같은 값으로 다시 정의됨
  title: '자유게시판',
  pageSize: 10,
  replyMode: 'ALL',
  title: '자유게시판',
};

export interface BoardOption {
  key: string;
  value: string;
}

interface BoardOptionConstructor {
  new (key: string, value: string): BoardOption;
  (key: string, value: string): BoardOption;
}

// [BadCode][API-21] new 로 호출하는 곳과 일반 호출하는 곳이 섞인 생성자 함수
const BoardOption = function (this: BoardOption, key: string, value: string): void {
  this.key = key;
  this.value = value;
} as unknown as BoardOptionConstructor;

export function optionPair(raw: { pageSize: number; replyMode: string }): BoardOption[] {
  const first = new BoardOption('pageSize', String(raw.pageSize));
  // [BadCode][FUN-08] 반환값이 없는 생성자 함수의 결과를 일반 호출로 사용
  const second = BoardOption('replyMode', raw.replyMode);
  return [first, second];
}

export function lastPageNumber(total: number): number {
  const pageSize = 10;
  if (total > 1000) {
    // [BadCode][DCL-01] const 로 선언한 pageSize 에 값을 다시 대입
    pageSize = 50;
  }
  return Math.ceil(total / pageSize);
}

export function pageTotal(total: number): number {
  var pageSize = 10;
  // [BadCode][TYP-09] 숫자 값을 함수처럼 호출
  var pages = Math.ceil(total / pageSize());
  return pages;
}

export function pinSlotsFree(pinnedCount: number, maxPins: number): boolean {
  const slotsLeft = maxPins - pinnedCount;
  // [BadCode][TYP-10] 숫자(slotsLeft)를 문자열 '0' 과 엄격 비교
  return slotsLeft !== '0';
}

export function replyModeLabel(mode: string): string {
  switch (mode) {
    case 'ALL':
      return '모두 허용';
    case 'MEMBER':
      return '회원만';
    // [BadCode][CTL-15] 앞에서 이미 사용한 case 값(MEMBER)을 다시 사용
    case 'MEMBER':
      return '답글 금지';
    default:
      return '알 수 없음';
  }
}

export function closedNotice(boardName: string): string {
  var reason = null;
  // [BadCode][TYP-11] null 값이 문자열 "null" 로 변환되어 연결됨
  return '게시판 운영 안내: ' + boardName + ' ' + reason;
}

export function boardDefaults(): Record<string, string> {
  const options: Record<string, string> = {};
  // [BadCode][OOP-28] 문자열은 prototype 으로 지정할 수 없음
  Object.setPrototypeOf(options, 'default');
  return options;
}
