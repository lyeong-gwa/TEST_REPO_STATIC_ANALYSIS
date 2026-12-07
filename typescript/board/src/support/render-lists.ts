import type { Attachment, Comment } from '../domain/types';

// 상세 화면 목록 HTML 조각
function escapeHtml(text: string): string {
  return text.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');
}

export function renderFiles(files: Attachment[]): string {
  let html = '';
  // [BadCode][COL-19] files.length 대신 배열 자체와 비교
  for (let i = 0; i < files; i++) {
    html += `<li>${escapeHtml(files[i].name)}</li>`;
  }
  return html;
}

export function renderComments(comments: Comment[]): string {
  let html = '';
  // [BadCode][COL-19] comments.length 대신 배열 자체와 비교
  for (let j = 0; j < comments; j++) {
    html += `<p>${escapeHtml(comments[j].body)}</p>`;
  }
  return html;
}

export function renderTags(tags: string[]): string {
  let html = '';
  // [BadCode][COL-19] tags.length 대신 배열 자체와 비교
  for (let k = 0; k < tags; k++) {
    html += `<a href="/search?tag=${encodeURIComponent(tags[k])}">${escapeHtml(tags[k])}</a>`;
  }
  return html;
}
