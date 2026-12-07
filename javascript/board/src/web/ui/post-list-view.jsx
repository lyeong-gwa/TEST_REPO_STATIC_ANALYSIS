import React from 'react';

// 게시글 목록 화면 컴포넌트
// [GoodCode][FRM-12] 읽는 state 속성만 정의
export default class PostListView extends React.Component {
  constructor(props) {
    super(props);
    this.state = { page: 1, total: 0, loaded: false };
  }

  nextPage() {
    // [GoodCode][FRM-09] setState 로 변경
    this.setState((s) => ({ page: s.page + 1 }));
  }

  addPosts() {