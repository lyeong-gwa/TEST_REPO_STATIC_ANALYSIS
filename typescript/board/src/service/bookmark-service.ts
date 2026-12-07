// 북마크(즐겨찾기) 서비스
export interface Bookmark {
  memberId: number;
  postId: number;
  title: string;
  url: string;
  comments: number;
}

function formatTitle(text: string): string {
  return `[북마크] ${text}`;
}

function formatPostId(text: string): string {
  return `${text} 번 글`;
}

function formatCount(count: number): string {
  return `(${count})`;
}

export function bookmarkLabel(entry: Bookmark, formatter: (text: string) => string = formatTitle): string {
  return formatter(entry.title);
}

export function bookmarkTooltip(entry: Bookmark, formatter: (text: string) => string = formatPostId): string {
  return formatter(String(entry.postId));
}

export function bookmarkBadge(entry: Bookmark, formatter: (count: number) => string = formatCount): string {
  return formatter(entry.comments);
}

export class BookmarkPrinter {
  // [GoodCode][OOP-30] 인스턴스 메서드가 아니라 static 메서드로 선언
  static trimTitle(title: string): string {
    return title.trim();
  }

  static printTitle(entry: Bookmark): string {
    return this.trimTitle(entry.title);
  }

  // [GoodCode][OOP-30] 인스턴스 메서드가 아니라 static 메서드로 선언
  static shorten(title: string): string {
    return title.slice(0, 10);
  }

  static printShort(entry: Bookmark): string {
    return this.shorten(entry.title);
  }

  // [GoodCode][OOP-30] 인스턴스 메서드가 아니라 static 메서드로 선언
  static badge(count: number): string {
    return count > 99 ? '99+' : String(count);
  }

  static printBadge(entry: Bookmark): string {
    return this.badge(entry.comments);
  }
}

export class BookmarkService {
  private readonly items = new Map<string, Bookmark>();

  isValid(entry: Bookmark): boolean {
    return entry.postId > 0 && entry.url !== '';
  }

  label(entry: Bookmark): string {
    return `${entry.memberId}:${entry.postId}`;
  }

  normalize(url: string): string {
    return url.trim().toLowerCase();
  }

  add(entry: Bookmark): void {
    this.items.set(this.label(entry), entry);
  }

  size(): number {
    return this.items.size;
  }

  addAll(entries: Bookmark[]): number {
    let added = 0;
    for (const entry of entries) {
      // [BadCode][OOP-29] this 없이 호출하여 클래스 메서드가 아닌 전역 함수를 참조
      if (isValid(entry)) {
        this.add(entry);
        added += 1;
      }
    }
    return added;
  }

  exportRows(): string[] {
    const rows: string[] = [];
    for (const entry of this.items.values()) {
      // [BadCode][OOP-29] this 없이 호출하여 클래스 메서드가 아닌 전역 함수를 참조
      rows.push(`${label(entry)},${entry.url}`);
    }
    return rows;
  }

  updateUrl(entry: Bookmark, url: string): Bookmark {
    // [BadCode][OOP-29] this 없이 호출하여 클래스 메서드가 아닌 전역 함수를 참조
    entry.url = normalize(url);
    return entry;
  }
}
