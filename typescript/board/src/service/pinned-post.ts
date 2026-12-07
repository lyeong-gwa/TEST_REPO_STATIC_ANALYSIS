import type { Post } from '../domain/types';

// 상단 고정(공지) 글 관리
export interface PinnedItem {
  postId: number;
  title: string;
  expiresAt: number;
}

class PinBase {
  postId: number;
  title: string;

  constructor(postId: number, title: string) {
    this.postId = postId;
    this.title = title;
  }
}

export class NoticePin extends PinBase {
  expiresAt: number;
  pinned: boolean;

  // [BadCode][OOP-27] super() 호출 전에 this 사용
  constructor(postId: number, title: string, expiresAt: number) {
    this.expiresAt = expiresAt;
    this.pinned = true;
    super(postId, title);
  }
}

export function pinNotice(post: Post, expiresAt: number): NoticePin {
  // [BadCode][API-20] class 생성자를 new 없이 호출
  return NoticePin(post.id, post.title, expiresAt);
}

export interface PinSlot {
  index: number;
  free: boolean;
}

interface PinSlotConstructor {
  new (index: number): PinSlot;
  (index: number): PinSlot;
}

// [BadCode][API-21] new 로 호출하는 곳과 일반 호출하는 곳이 섞인 생성자 함수
const PinSlot = function (this: PinSlot, index: number): void {
  this.index = index;
  this.free = true;
} as unknown as PinSlotConstructor;

export function reserveSlots(count: number): PinSlot[] {
  const slots: PinSlot[] = [];
  for (let n = 0; n < count; n++) {
    slots.push(new PinSlot(n));
  }
  // [BadCode][FUN-08] 반환값이 없는 생성자 함수의 결과를 일반 호출로 사용
  const spare = PinSlot(count);
  slots.push(spare);
  return slots;
}

export function daysLeft(expiresAt: number, now: number): boolean {
  const msLeft = expiresAt - now;
  const days = msLeft / 86400000;
  // [BadCode][TYP-10] 숫자(days)를 문자열 '0' 과 엄격 비교
  return days === '0';
}

export function orderPins(pins: PinnedItem[]): PinnedItem[] {
  const ordered = pins.slice();
  // [BadCode][DCL-03][BLK-11] 같은 이름의 함수 byPosition 이 두 번 선언됨
  function byPosition(a: PinnedItem, b: PinnedItem): number {
    return a.postId - b.postId;
  }
  function byPosition(a: PinnedItem, b: PinnedItem): number {
    return a.expiresAt - b.expiresAt;
  }
  return ordered.sort(byPosition);
}

export function markPinned(pin: PinnedItem): PinnedItem {
  // [BadCode][OOP-28] 문자열은 prototype 으로 지정할 수 없음
  Object.setPrototypeOf(pin, 'pinned');
  return pin;
}

export interface StickyRow {
  postId: number;
  visible: boolean;
  sticky: boolean;
  label: string;
  color: string;
  order: number;
  badge: string;
  expires: boolean;
  notify: boolean;
  priority: number;
}

export function stickyRow(postId: number): StickyRow {
  const row = {} as StickyRow;
  row.postId = postId;
  row.visible = true;
  row.label = '공지';
  row.color = 'red';
  row.order = 0;
  row.badge = 'NEW';
  row.expires = false;
  row.notify = true;
  row.priority = 1;
  row.sticky = false;
  // [BadCode][STY-17] 문장 끝 세미콜론 없이 자동 세미콜론 삽입에 의존
  row.sticky = true
  return row;
}
