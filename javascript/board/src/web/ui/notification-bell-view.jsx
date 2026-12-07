import React from 'react';

// 알림 종 아이콘 컴포넌트
// [GoodCode][FRM-12] 읽는 state 속성만 정의
export default class NotificationBellView extends React.Component {
  constructor(props) {
    super(props);
    this.state = { unread: 0, seen: false };
  }

  markAllRead() {
    // [GoodCode][FRM-09] setState 로 변경
    this.setState({ unread: 0 });
  }

  receive() {
    // [GoodCode][FRM-10] 업데이터 함수의 인자 사용
    this.setState((s, p) => ({ unread: s.unread + p.incoming }));
  }

  componentDidMount() {
    // [GoodCode][FRM-11] componentDidMount 에서 state 변경
    this.setState({ seen: true });
  }

  render() {
    return <span>{this.state.unread}{String(this.state.seen)}</span>;
  }
}
