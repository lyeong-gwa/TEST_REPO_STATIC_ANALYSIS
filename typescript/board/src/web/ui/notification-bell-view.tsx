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
export default class NotificationBellView extends React.Component<NotificationBellProps, NotificationBellViewState> {
  constructor(props: NotificationBellProps) {
    super(props);
    // [GoodCode][FRM-12] 읽지 않는 state 속성 expanded 를 제거
    this.state = { unread: 0, remaining: 0, focused: false };
  }

  changeUnread(value: number): void {
    // [GoodCode][FRM-09] setState 로 변경
    this.setState({ unread: value });
  }

  updateRemaining(): void {
    // [GoodCode][FRM-10] 업데이터 함수의 인자 사용
    this.setState((s, p) => ({ remaining: p.limit - s.unread }));
  }

  componentDidMount(): void {
    // [GoodCode][FRM-11] componentDidMount 에서 state 변경
    this.setState({ focused: true });
  }

  render(): React.ReactNode {
    return <div>{this.state.unread}{this.state.remaining}{String(this.state.focused)}</div>;
  }
}
