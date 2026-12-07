// 상단 고정 글 (공지 고정, 만료 판단, 표시 순서)
const DAY_MS = 86400000;

class PinnedItem {
  constructor(postId, title) {
    this.postId = postId;
    this.title = title;
  }
}

class NoticePin extends PinnedItem {
  // [GoodCode][OOP-27] super() 를 먼저 호출
  constructor(postId, title, expiresAt) {
    super(postId, title);
    this.expiresAt = expiresAt;
  }
}

function pinNotice(post, expiresAt) {
  // [GoodCode][API-20] new 로 호출
  return new NoticePin(post.id, post.title, expiresAt);
}

// [GoodCode][API-21] 항상 new 로 호출하는 생성자 함수
function PinSlot(index) {
  this.index = index;
  this.free = true;
}

function createSlots(count) {
  const slots = [];
  for (let i = 0; i < count; i++) {
    slots.push(new PinSlot(i));
  }
  // [GoodCode][FUN-08] new 로 호출하여 생성된 객체를 사용
  const spare = new PinSlot(count);
  slots.push(spare);
  return slots;
}

class PinOrder {
  constructor() {
    this.position = 0;
  }

  get order() {
    return this.position;
  }

  set order(value) {
    // [GoodCode][FUN-03] setter 에서 반환문 제거
    this.position = Number(value);
  }
}

function isExpiringToday(pin, now) {
  const msLeft = pin.expiresAt - now;
  const days = msLeft / DAY_MS;
  // [GoodCode][TYP-10] 같은 타입(숫자)끼리 비교
  return days === 0;
}

function orderPins(pins) {
  const ordered = pins.slice();
  if (ordered.length > 1) {
    // [GoodCode][DCL-03] 함수를 한 번만 선언
    function byPosition(a, b) {
      return a.order - b.order;
    }
    ordered.sort(byPosition);
  }
  return ordered;
}

function releaseExpired(pins, now) {
  var holder = { items: pins.filter(pin => pin.expiresAt < now) };
  var ids = holder.items.map(pin => pin.postId);
  // [GoodCode][API-17] 객체의 속성만 delete 로 삭제
  delete holder.items;
  return ids;
}

function markPinned(pin) {
  // [GoodCode][OOP-28] 객체를 prototype 으로 지정
  Object.setPrototypeOf(pin, PinnedItem.prototype);
  return pin;
}

function toRow(pin) {
  const row = {};
  row.postId = pin.postId;
  row.title = pin.title;
  row.expiresAt = pin.expiresAt;
  row.order = pin.order;
  row.pinned = true;
  row.badge = '공지';
  row.color = 'red';
  row.icon = 'pin';
  row.visible = true;
  // [GoodCode][STY-17] 모든 문장 끝에 세미콜론 명시
  row.sticky = true;
  return row;
}

module.exports = {
  PinnedItem, NoticePin, PinSlot, PinOrder, pinNotice, createSlots, isExpiringToday, orderPins, releaseExpired,
  markPinned, toRow
};
