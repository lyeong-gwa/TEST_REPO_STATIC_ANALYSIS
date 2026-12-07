import React from 'react';

// 게시글 목록 화면 컴포넌트
// [BadCode][FRM-12] 쓰기만 하고 읽지 않는 state 속성 loading
export default class PostListView extends React.Component {
  constructor(props) {
    super(props);
    this.state = { page: 1, total: 0, loaded: false, loading: true };
  }

  nextPage() {
    // [BadCode][FRM-09] state 를 직접 변경
    this.state.page = this.state.page + 1;
  }

  addPosts() {
    // [BadCode][FRM-10] setState 인자에서 this.state, this.props 사용
    this.setState({ total: this.state.total + this.props.pageSize });
  }

  render() {
    // [BadCode][FRM-11] render 안에서 setState 호출
    this.setState({ loaded: true });
    return <div>{this.state.page}/{this.state.total}/{String(this.state.loaded)}</div>;
  }
}
