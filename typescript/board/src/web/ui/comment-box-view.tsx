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
// [BadCode][FRM-12] 정의되지 않은 state 속성 totalCount 를 읽음
export default class CommentBoxView extends React.Component<CommentBoxProps, CommentBoxViewState> {
  constructor(props: CommentBoxProps) {
    super(props);
    this.state = { draft: '', remaining: 0, focused: false };
  }

  changeDraft(value: string): void {
    // [BadCode][FRM-09] state 를 직접 변경
    this.state.draft = value;
  }

  updateRemaining(): void {
    // [BadCode][FRM-10] setState 인자에서 this.state, this.props 사용
    this.setState({ remaining: this.props.maxLength - this.state.draft.length });
  }

  summary(): string {
    return `${this.state.draft.length}/${this.state.totalCount}`;
  }

  render(): React.ReactNode {
    // [BadCode][FRM-11] render 안에서 setState 호출
    this.setState({ focused: true });
    return <div>{this.state.draft}{this.state.remaining}{String(this.state.focused)}{this.summary()}</div>;
  }
}
