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
    // [GoodCode][FRM-10] 업데이터 함수의 인자 사용
    this.setState((s, p) => ({ total: s.total + p.pageSize }));
  }

  componentDidMount() {
    // [GoodCode][FRM-11] componentDidMount 에서 state 변경
    this.setState({ loaded: true });
  }

  render() {
    return <div>{this.state.page}/{this.state.total}/{String(this.state.loaded)}</div>;
  }
}
