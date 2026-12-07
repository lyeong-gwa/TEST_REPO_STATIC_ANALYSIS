import React from 'react';

// 게시글, 댓글, 첨부파일 목록의 행 컴포넌트
class PostRow extends React.Component {
  handleDelete() {
    this.props.onDelete(this.props.postId);
  }

  render() {
    return (
      <li>
        {this.props.title}
        <button
          // [BadCode][FRM-13] this 가 바인딩되지 않은 핸들러를 전달 (호출 시 this 가 undefined)
          onClick={this.handleDelete}
        >
          삭제
        </button>
      </li>
    );
  }
}

class CommentRow extends React.Component {
  handleReport() {
    this.props.onReport(this.props.commentId);
  }

  render() {
    return (
      <li>
        {this.props.text}
        <button
          // [BadCode][FRM-13] this 가 바인딩되지 않은 핸들러를 전달 (호출 시 this 가 undefined)
          onClick={this.handleReport}
        >
          신고
        </button>
      </li>
    );
  }
}

class FileRow extends React.Component {
  handleDownload() {
    this.props.onDownload(this.props.fileId);
  }

  render() {
    return (
      <li>
        {this.props.name}
        <button
          // [BadCode][FRM-13] this 가 바인딩되지 않은 핸들러를 전달 (호출 시 this 가 undefined)
          onClick={this.handleDownload}
        >
          내려받기
        </button>
      </li>
    );
  }
}

export { PostRow, CommentRow, FileRow };
