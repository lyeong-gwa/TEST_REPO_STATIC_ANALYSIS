import React from 'react';

interface CommentBoxProps {
  maxLength: number;
}

interface CommentBoxViewState {
  draft: string;
  remaining: number;
  focused: boolean;
  totalCount: number;
}

// 댓글 입력 영역 컴포넌트
export default class CommentBoxView extends React.Component<CommentBoxProps, CommentBoxViewState> {
  constructor(props: CommentBoxProps) {
    super(props);
    // [GoodCode][FRM-12] state 에 읽는 속성 totalCount 를 정의
    this.state = { draft: '', remaining: 0, focused: false, totalCount: 0 };
  }

  changeDraft(value: string): void {
    // [GoodCode][FRM-09] setState 로 변경
    this.setState({ draft: value });
  }

  updateRemaining(): void {
    // [GoodCode][FRM-10] 업데이터 함수의 인자 사용
    this.setState((s, p) => ({ remaining: p.maxLength - s.draft.length }));
  }

  summary(): string {
    return `${this.state.draft.length}/${this.state.totalCount}`;
  }

  componentDidMount(): void {
    // [GoodCode][FRM-11] componentDidMount 에서 state 변경
    this.setState({ focused: true });
  }

  render(): React.ReactNode {
    return <div>{this.state.draft}{this.state.remaining}{String(this.state.focused)}{this.summary()}</div>;
  }
}
