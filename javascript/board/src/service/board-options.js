// 게시판별 표시 옵션 (페이지 크기, 답글 허용 방식, 고정 글 한도)
const constants = require('../config/constants');

const MAX_PINS = 3;

const DEFAULT_OPTIONS = {
  // [BadCode][COL-17] title 속성이 뒤에서 다시 정의됨
  title: '자유게시판',
  pageSize: constants.PAGE_SIZE_DEFAULT,
  replyMode: 'ALL',
  title: '자유게시판'
};

// [BadCode][API-21] new 로 호출하는 곳과 일반 호출하는 곳이 섞인 생성자 함수
function BoardOption(key, value) {
  this.key = key;
  this.value = value;
}

function buildOptions(raw) {
  const first = new BoardOption('pageSize', raw.pageSize);
  // [BadCode][FUN-08] 반환값이 없는 생성자 함수의 결과를 값으로 사용
  const second = BoardOption('replyMode', raw.replyMode);
  return [first, second];
}

function lastPageNumber(total) {
  const pageSize = 10;
  if (total > 1000) {
    // [BadCode][DCL-01] const 로 선언한 pageSize 에 값을 다시 대입
    pageSize = 50;
  }
  return Math.ceil(total / pageSize);
}

function pageCountOf(total) {
  var pageSize = 10;
  // [BadCode][TYP-09] 숫자 값을 함수처럼 호출
  var pages = Math.ceil(total / pageSize());
  return pages;
}

function hasPinRoom(pinnedCount) {
  const slotsLeft = MAX_PINS - pinnedCount;
  // [BadCode][TYP-10] 숫자(slotsLeft)를 문자열 '0' 과 엄격 비교
  return slotsLeft !== '0';
}

function replyModeLabel(mode) {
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

function closingNotice(boardName) {
  var reason = null;
  // [BadCode][TYP-11] null 값이 문자열 "null" 로 변환되어 붙음
  return '게시판 폐쇄 안내: ' + boardName + ' ' + reason;
}

function createBoardOptions() {
  const options = {};
  // [BadCode][OOP-28] 문자열은 prototype 으로 지정할 수 없음
  Object.setPrototypeOf(options, 'default');
  return options;
}

function mergeOptions(base, override) {
  const merged = Object.assign({}, base);
  // [BadCode][COL-11] hasOwnProperty 필터 없는 for...in (프로토타입 속성까지 복사)
  for (const key in override) {
    merged[key] = override[key];
  }
  return merged;
}

module.exports = {
  DEFAULT_OPTIONS, buildOptions, lastPageNumber, pageCountOf, hasPinRoom, replyModeLabel, closingNotice,
  createBoardOptions, mergeOptions
};
