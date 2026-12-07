import React from 'react';

interface PostListProps {
  pageSize: number;
}

interface PostListViewState {
  page: number;
  remaining: number;
  focused: boolean;
}

// 게시글 목록 컴포넌트
// [BadCode][FRM-12] 쓰기만 하고 읽지 않는 state 속성 loading
export default class PostListView extends React.Component<PostListProps, PostListViewState> {
  constructor(props: PostListProps) {
    super(props);
    this.state = { page: 0, remaining: 0, focused: false, loading: true };
  }

  changePage(value: number): void {
    // [BadCode][FRM-09] state 를 직접 변경
    this.state.page = value;
  }

  updateRemaining(): void {
    // [BadCode][FRM-10] setState 인자에서 this.state, this.props 사용
    this.setState({ remaining: this.props.pageSize - this.state.page });
  }

  render(): React.ReactNode {
    // [BadCode][FRM-11] render 안에서 setState 호출
    this.setState({ focused: true });
    return <div>{this.state.page}{this.state.remaining}{String(this.state.focused)}</div>;
  }
}
