import React from 'react';

// 댓글 입력 영역 컴포넌트
// [GoodCode][FRM-12] state 에 totalCount 를 정의
export default class CommentBoxView extends React.Component {
  constructor(props) {
    super(props);
    this.state = { draft: '', remaining: 0, focused: false, totalCount: 0 };
  }

  changeDraft(value) {
    // [GoodCode][FRM-09] setState 로 변경
    this.setState({ draft: value });
  }

  updateRemaining() {
    // [GoodCode][FRM-10] 업데이터 함수의 인자 사용
    this.setState((s, p) => ({ remaining: p.maxLength - s.draft.length }));
  }

  summary() {
    return `${this.state.draft.length}/${this.state.totalCount}`;
  }

  componentDidMount() {
    // [GoodCode][FRM-11] componentDidMount 에서 state 변경
    this.setState({ focused: true });
  }

  render() {
    return <div>{this.state.draft}{this.state.remaining}{String(this.state.focused)}{this.summary()}</div>;
  }
}
