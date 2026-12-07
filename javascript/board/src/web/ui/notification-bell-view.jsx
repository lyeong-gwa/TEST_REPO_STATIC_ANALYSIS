import React from 'react';

// 알림 종 아이콘 컴포넌트
// [BadCode][FRM-12] 쓰기만 하고 읽지 않는 state 속성 expanded
export default class NotificationBellView extends React.Component {
  constructor(props) {
    super(props);
    this.state = { unread: 0, seen: false, expanded: false };
  }

  markAllRead() {
    // [BadCode][FRM-09] state 를 직접 변경
    this.state.unread = 0;
  }

  receive() {
    // [BadCode][FRM-10] setState 인자에서 this.state, this.props 사용
    this.setState({ unread: this.state.unread + this.props.incoming });
  }

  render() {
    // [BadCode][FRM-11] render 안에서 setState 호출
    this.setState({ seen: true });
    return <span>{this.state.unread}{String(this.state.seen)}</span>;
  }
}
