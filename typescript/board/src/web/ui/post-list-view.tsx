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