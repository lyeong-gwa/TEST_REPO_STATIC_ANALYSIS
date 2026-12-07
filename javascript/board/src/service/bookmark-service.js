// 회원별 북마크(관심 글) 관리와 화면 표시용 문자열

// [BadCode][FUN-06] 기본 매개변수가 본문 안에 선언된 중첩 함수 formatTitle 를 참조
function bookmarkLabel(entry, formatter = formatTitle) {
  function formatTitle(text) {
    return `[북마크] ${text}`;
  }
  return formatter(entry.title) || formatTitle(entry.title);
}

// [BadCode][FUN-06] 기본 매개변수가 본문 안에 선언된 중첩 함수 formatAddedAt 를 참조
function bookmarkTooltip(entry, formatter = formatAddedAt) {
  function formatAddedAt(text) {
    return `${text} 에 추가됨`;
  }
  return formatter(entry.addedAt) || formatAddedAt(entry.addedAt);
}

// [BadCode][FUN-06] 기본 매개변수가 본문 안에 선언된 중첩 함수 formatCount 를 참조
function bookmarkBadge(entry, formatter = formatCount) {
  function formatCount(count) {
    return `(${count})`;
  }
  return formatter(entry.comments) || formatCount(entry.comments);
}

class BookmarkFormatter {
  trimTitle(title) {
    return String(title).trim();
  }

  static printTitle(entry) {
    // [BadCode][OOP-30] static 메서드에서 this 로 인스턴스 메서드에 접근
    return this.trimTitle(entry.title);
  }

  shorten(title) {
    return title.length > 20 ? `${title.slice(0, 20)}...` : title;
  }

  static printShort(entry) {
    // [BadCode][OOP-30] static 메서드에서 this 로 인스턴스 메서드에 접근
    return this.shorten(entry.title);
  }

  badge(count) {
    return count > 99 ? '99+' : String(count);
  }

  static printBadge(entry) {
    // [BadCode][OOP-30] static 메서드에서 this 로 인스턴스 메서드에 접근
    return this.badge(entry.comments);
  }
}

class BookmarkService {
  constructor() {
    this.items = new Map();
  }

  normalize(url) {
    return String(url).trim().toLowerCase();
  }

  isValid(entry) {
    return entry.memberId > 0 && entry.postId > 0;
  }

  label(entry) {
    return `${entry.memberId}:${entry.postId}`;
  }

  add(memberId, postId, url) {
    const entry = { memberId, postId, url: this.normalize(url) };
    this.items.set(this.label(entry), entry);
    return entry;
  }

  size() {
    return this.items.size;
  }

  addAll(entries) {
    let added = 0;
    for (const entry of entries) {
      // [BadCode][OOP-29] this 없이 호출하여 전역 함수를 참조함
      if (isValid(entry)) {
        this.add(entry.memberId, entry.postId, entry.url);
        added += 1;
      }
    }
    return added;
  }

  exportRows() {
    const rows = [];
    for (const entry of this.items.values()) {
      // [BadCode][OOP-29] this 없이 호출하여 전역 함수를 참조함
      rows.push(`${label(entry)},${entry.url}`);
    }
    return rows;
  }

  changeUrl(memberId, postId, url) {
    const entry = this.items.get(this.label({ memberId, postId }));
    if (!entry) {
      return null;
    }
    // [BadCode][OOP-29] this 없이 호출하여 전역 함수를 참조함
    entry.url = normalize(url);
    return entry;
  }
}

module.exports = { BookmarkService, BookmarkFormatter, bookmarkLabel, bookmarkTooltip, bookmarkBadge };
