// 상단 고정 글 (공지 고정, 만료 판단, 표시 순서)
const DAY_MS = 86400000;

class PinnedItem {
  constructor(postId, title) {
    this.postId = postId;
    this.title = title;
  }
}

class NoticePin extends PinnedItem {
  // [BadCode][OOP-27] super() 호출 전에 this 사용
  constructor(postId, title, expiresAt) {
    this.expiresAt = expiresAt;
    super(postId, title);
  }
}

function pinNotice(post, expiresAt) {
  // [BadCode][API-20] class 생성자를 new 없이 호출
  return NoticePin(post.id, post.title, expiresAt);
}

// [BadCode][API-21] new 로 호출하는 곳과 일반 호출하는 곳이 섞인 생성자 함수
function PinSlot(index) {
  this.index = index;
  this.free = true;
}

function createSlots(count) {
  const slots = [];
  for (let i = 0; i < count; i++) {
    slots.push(new PinSlot(i));
  }
  // [BadCode][FUN-08] 반환값이 없는 생성자 함수의 결과를 값으로 사용
  const spare = PinSlot(count);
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
    this.position = Number(value);
    // [BadCode][FUN-03] setter 에서 값을 반환
    return this.position;
  }
}

function isExpiringToday(pin, now) {
  const msLeft = pin.expiresAt - now;
  const days = msLeft / DAY_MS;
  // [BadCode][TYP-10] 숫자(days)를 문자열 '0' 과 엄격 비교
  return days === '0';
}

function orderPins(pins) {
  const ordered = pins.slice();
  if (ordered.length > 1) {
    // [BadCode][DCL-03] 같은 이름의 함수 byPosition 이 두 번 선언됨
    function byPosition(a, b) {
      return a.postId - b.postId;
    }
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
  // [BadCode][API-17] 변수는 delete 로 삭제할 수 없음
  delete holder;
  return ids;
}

function markPinned(pin) {
  // [BadCode][OOP-28] 문자열은 prototype 으로 지정할 수 없음
  Object.setPrototypeOf(pin, 'pinned');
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
  // [BadCode][STY-17] 문장 끝 세미콜론 없이 자동 세미콜론 삽입에 의존
  row.sticky = true
  return row;
}

module.exports = {
  PinnedItem, NoticePin, PinSlot, PinOrder, pinNotice, createSlots, isExpiringToday, orderPins, releaseExpired,
  markPinned, toRow
};
