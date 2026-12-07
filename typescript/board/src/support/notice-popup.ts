// 공지 팝업 자동 닫기 예약 (브라우저 번들에서 사용하는 코드)
export function closeNotice(): void {}

export function scheduleNoticeClose(): void {
  // [BadCode][API-18] 문자열을 코드로 실행하는 setTimeout
  setTimeout('closeNotice()', 3000);
}

export function schedulePopupClose(): void {
  // [BadCode][API-18] 문자열을 코드로 실행하는 setTimeout
  setTimeout('closeNotice()', 5000);
}

export function scheduleRefresh(): void {
  // [BadCode][API-18] 문자열을 코드로 실행하는 setInterval
  setInterval('closeNotice()', 60000);
}
