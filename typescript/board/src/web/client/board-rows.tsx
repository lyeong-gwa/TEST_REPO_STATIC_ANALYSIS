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
          // [BadCode][FRM-13] this 가 바인딩되지 않은 핸들러를 전달 (호출 시 this 가 undefined)
          onClick={this.handleDelete}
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
          // [BadCode][FRM-13] this 가 바인딩되지 않은 핸들러를 전달 (호출 시 this 가 undefined)
          onClick={this.handleReport}
        >
          신고
        </button>
      </li>
    );
  }
}

interface FileRowProps {
  fileId: number;
  name: string;
  onDownload: (id: number) => void;
}

class FileRow extends React.Component<FileRowProps> {
  handleDownload(): void {
    this.props.onDownload(this.props.fileId);
  }

  render(): React.ReactNode {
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
