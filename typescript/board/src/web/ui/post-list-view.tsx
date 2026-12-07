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
export default class PostListView extends React.Component<PostListProps, PostListViewState> {
  constructor(props: PostListProps) {
    super(props);
    // [GoodCode][FRM-12] 읽지 않는 state 속성 loading 를 제거
    this.state = { page: 0, remaining: 0, focused: false };
  }

  changePage(value: number): void {
    // [GoodCode][FRM-09] setState 로 변경
    this.setState({ page: value });
  }

  updateRemaining(): void {
    // [GoodCode][FRM-10] 업데이터 함수의 인자 사용
    this.setState((s, p) => ({ remaining: p.pageSize - s.page }));
  }

  componentDidMount(): void {
    // [GoodCode][FRM-11] componentDidMount 에서 state 변경
    this.setState({ focused: true });
  }

  render(): React.ReactNode {
    return <div>{this.state.page}{this.state.remaining}{String(this.state.focused)}</div>;
  }
}
