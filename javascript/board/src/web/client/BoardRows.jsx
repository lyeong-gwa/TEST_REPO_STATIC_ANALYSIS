import React from 'react';

// 게시글, 댓글, 첨부파일 목록의 행 컴포넌트
class PostRow extends React.Component {
  constructor(props) {
    super(props);
    this.handleDelete = this.handleDelete.bind(this);
  }

  handleDelete() {
    this.props.onDelete(this.props.postId);
  }

  render() {
    return (
      <li>
        {this.props.title}
        <button
          // [GoodCode][FRM-13] 생성자에서 bind 한 핸들러를 전달
          onClick={this.handleDelete}
        >
          삭제
        </button>
      </li>
    );
  }
}

class CommentRow extends React.Component {
  constructor(props) {
    super(props);
    this.handleReport = this.handleReport.bind(this);
  }

  handleReport() {
    this.props.onReport(this.props.commentId);
  }

  render() {
    return (
      <li>
        {this.props.text}
        <button
          // [GoodCode][FRM-13] 생성자에서 bind 한 핸들러를 전달
          onClick={this.handleReport}
        >
          신고
        </button>
      </li>
    );
  }
}

class FileRow extends React.Component {
  constructor(props) {
    super(props);
    this.handleDownload = this.handleDownload.bind(this);
  }

  handleDownload() {
    this.props.onDownload(this.props.fileId);
  }

  render() {
    return (
      <li>
        {this.props.name}
        <button
          // [GoodCode][FRM-13] 생성자에서 bind 한 핸들러를 전달
          onClick={this.handleDownload}
        >
          내려받기
        </button>
      </li>
    );
  }
}

export { PostRow, CommentRow, FileRow };
