import React from 'react';

interface NotificationBellProps {
  limit: number;
}

interface NotificationBellViewState {
  unread: number;
  remaining: number;
  focused: boolean;
}

// 알림 종 아이콘 컴포넌트
// [BadCode][FRM-12] 쓰기만 하고 읽지 않는 state 속성 expanded
export default class NotificationBellView extends React.Component<NotificationBellProps, NotificationBellViewState> {
  constructor(props: NotificationBellProps) {
    super(props);
    this.state = { unread: 0, remaining: 0, focused: false, expanded: true };
  }

  changeUnread(value: number): void {
    // [BadCode][FRM-09] state 를 직접 변경
    this.state.unread = value;
  }

  updateRemaining(): void {
    // [BadCode][FRM-10] setState 인자에서 this.state, this.props 사용
    this.setState({ remaining: this.props.limit - this.state.unread });
  }

  render(): React.ReactNode {
    // [BadCode][FRM-11] render 안에서 setState 호출
    this.setState({ focused: true });
    return <div>{this.state.unread}{this.state.remaining}{String(this.state.focused)}</div>;
  }
}
