// 게시판별 표시 옵션 (페이지 크기, 답글 허용 방식, 고정 글 한도)
const constants = require('../config/constants');

const MAX_PINS = 3;

const DEFAULT_OPTIONS = {
  // [GoodCode][COL-17] 중복 속성 제거
  title: '자유게시판',
  pageSize: constants.PAGE_SIZE_DEFAULT,
  replyMode: 'ALL'
};

// [GoodCode][API-21] 항상 new 로 호출하는 생성자 함수
function BoardOption(key, value) {
  this.key = key;
  this.value = value;
}

function buildOptions(raw) {
  const first = new BoardOption('pageSize', raw.pageSize);
  // [GoodCode][FUN-08] new 로 호출하여 생성된 객체를 사용
  const second = new BoardOption('replyMode', raw.replyMode);
  return [first, second];
}

function lastPageNumber(total) {
  // [GoodCode][DCL-01] 값이 바뀌는 변수는 let 으로 선언
  let pageSize = 10;
  if (total > 1000) {
    pageSize = 50;
  }
  return Math.ceil(total / pageSize);
}

function pageCountOf(total) {
  var pageSize = 10;
  // [GoodCode][TYP-09] 숫자 값을 그대로 사용
  var pages = Math.ceil(total / pageSize);
  return pages;
}

function hasPinRoom(pinnedCount) {
  const slotsLeft = MAX_PINS - pinnedCount;
  // [GoodCode][TYP-10] 같은 타입(숫자)끼리 비교
  return slotsLeft !== 0;
}

function replyModeLabel(mode) {
  switch (mode) {
    case 'ALL':
      return '모두 허용';
    case 'MEMBER':
      return '회원만';
    // [GoodCode][CTL-15] 서로 다른 case 값 사용
    case 'NONE':
      return '답글 금지';
    default:
      return '알 수 없음';
  }
}

function closingNotice(boardName) {
  var reason = '';
  // [GoodCode][TYP-11] 빈 문자열로 초기화한 값을 연결
  return '게시판 폐쇄 안내: ' + boardName + ' ' + reason;
}

function createBoardOptions() {
  const options = {};
  // [GoodCode][OOP-28] 객체를 prototype 으로 지정
  Object.setPrototypeOf(options, DEFAULT_OPTIONS);
  return options;
}

function mergeOptions(base, override) {
  const merged = Object.assign({}, base);
  // [GoodCode][COL-11] Object.keys() 로 자기 속성만 순회
  for (const key of Object.keys(override)) {
    merged[key] = override[key];
  }
  return merged;
}

module.exports = {
  DEFAULT_OPTIONS, buildOptions, lastPageNumber, pageCountOf, hasPinRoom, replyModeLabel, closingNotice,
  createBoardOptions, mergeOptions
};
