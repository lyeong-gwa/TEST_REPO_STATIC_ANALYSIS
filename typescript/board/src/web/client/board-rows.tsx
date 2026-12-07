import React from 'react';

// 게시글, 댓글, 첨부파일 목록의 행 컴포넌트
interface PostRowProps {
  postId: number;
  title: string;
  onDelete: (id: number) => void;
}

class PostRow extends React.Component<PostRowProps> {
  handleDelete(): void {
    this.props.onDelete(this.props.postId);
  }

  render(): React.ReactNode {
    return (
      <li>
        {this.props.title}
        <button
          // [GoodCode][FRM-13] 화살표 함수로 감싸서 this 를 유지
          onClick={() => this.handleDelete()}
        >
          삭제
        </button>
      </li>
    );
  }
}

interface CommentRowProps {
  commentId: number;
  text: string;
  onReport: (id: number) => void;
}

class CommentRow extends React.Component<CommentRowProps> {
  handleReport(): void {
    this.props.onReport(this.props.commentId);
  }

  render(): React.ReactNode {
    return (
      <li>
        {this.props.text}
        <button