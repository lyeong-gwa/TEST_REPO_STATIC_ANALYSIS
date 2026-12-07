// 브라우저 번들의 진입점: 화면 스크립트(AngularJS, Vue)를 등록하고 공지 팝업 타이머를 예약한다.
// Node(npm start 포함)에서는 아무것도 실행하지 않으며, 브라우저에서 document 가 있을 때만 자동으로 시작한다.
import { registerAttachmentPanelApp } from './angular/attachment-panel-app';
import { registerMemberAdminApp } from './angular/member-admin-app';
import { registerPostListApp } from './angular/post-list-app';
import { mountPostView } from './client/post-view';
import { refreshClient } from '../support/client-hooks';
import { closeNotice, scheduleNoticeClose, schedulePopupClose, scheduleRefresh } from '../support/notice-popup';

export function initBoardPage(memberName: string, postId: number, fileName: string): void {
  registerPostListApp();
  registerMemberAdminApp();
  registerAttachmentPanelApp();
  mountPostView();
  scheduleNoticeClose();
  schedulePopupClose();
  scheduleRefresh();
  closeNotice();
  refreshClient(memberName, postId, fileName);
}

if ('document' in globalThis) {
  initBoardPage(boardPage.memberName, boardPage.postId, boardPage.fileName);
}
