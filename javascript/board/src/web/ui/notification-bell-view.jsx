import React from 'react';

// 알림 종 아이콘 컴포넌트
// [GoodCode][FRM-12] 읽는 state 속성만 정의
export default class NotificationBellView extends React.Component {
  constructor(props) {
    super(props);
    this.state = { unread: 0, seen: false };
  }

  markAllRead() {