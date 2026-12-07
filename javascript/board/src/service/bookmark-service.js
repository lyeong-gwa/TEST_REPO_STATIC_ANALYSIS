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
  // [GoodCode][OOP-30] static 으로 선언하여 static 메서드에서 호출 가능하게 함
  static trimTitle(title) {
    return String(title).trim();
  }

  static printTitle(entry) {
    return this.trimTitle(entry.title);
  }

  // [GoodCode][OOP-30] static 으로 선언하여 static 메서드에서 호출 가능하게 함
  static shorten(title) {
    return title.length > 20 ? `${title.slice(0, 20)}...` : title;
  }

  static printShort(entry) {
    return this.shorten(entry.title);
  }

  // [GoodCode][OOP-30] static 으로 선언하여 static 메서드에서 호출 가능하게 함
  static badge(count) {
    return count > 99 ? '99+' : String(count);
  }

  static printBadge(entry) {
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
      // [GoodCode][OOP-29] this 로 클래스 메서드 호출
      if (this.isValid(entry)) {
        this.add(entry.memberId, entry.postId, entry.url);
        added += 1;
      }
    }
    return added;
  }

  exportRows() {
    const rows = [];
    for (const entry of this.items.values()) {
      // [GoodCode][OOP-29] this 로 클래스 메서드 호출
      rows.push(`${this.label(entry)},${entry.url}`);
    }
    return rows;
  }

  changeUrl(memberId, postId, url) {
    const entry = this.items.get(this.label({ memberId, postId }));
    if (!entry) {
      return null;
    }
    // [GoodCode][OOP-29] this 로 클래스 메서드 호출
    entry.url = this.normalize(url);
    return entry;
  }
}

module.exports = { BookmarkService, BookmarkFormatter, bookmarkLabel, bookmarkTooltip, bookmarkBadge };
