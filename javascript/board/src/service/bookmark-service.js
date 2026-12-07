// 회원별 북마크(관심 글) 관리와 화면 표시용 문자열

function formatTitle(text) {
  return `[북마크] ${text}`;
}

function formatAddedAt(text) {
  return `${text} 에 추가됨`;
}

function formatCount(count) {
  return `(${count})`;
}

// [GoodCode][FUN-06] 기본 매개변수가 참조하는 formatTitle 를 바깥 범위로 이동
function bookmarkLabel(entry, formatter = formatTitle) {
  return formatter(entry.title) || formatTitle(entry.title);
}

// [GoodCode][FUN-06] 기본 매개변수가 참조하는 formatAddedAt 를 바깥 범위로 이동
function bookmarkTooltip(entry, formatter = formatAddedAt) {
  return formatter(entry.addedAt) || formatAddedAt(entry.addedAt);
}

// [GoodCode][FUN-06] 기본 매개변수가 참조하는 formatCount 를 바깥 범위로 이동
function bookmarkBadge(entry, formatter = formatCount) {
  return formatter(entry.comments) || formatCount(entry.comments);
}

class BookmarkFormatter {