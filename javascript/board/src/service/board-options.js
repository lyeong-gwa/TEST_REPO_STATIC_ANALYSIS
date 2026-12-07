// 게시판별 표시 옵션 (페이지 크기, 답글 허용 방식, 고정 글 한도)
const constants = require('../config/constants');

const MAX_PINS = 3;

const DEFAULT_OPTIONS = {
  // [GoodCode][COL-17] 중복 속성 제거
  title: '자유게시판',
  pageSize: constants.PAGE_SIZE_DEFAULT,
  replyMode: 'ALL'
};
