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