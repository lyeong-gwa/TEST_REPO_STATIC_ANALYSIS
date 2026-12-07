// 목록 화면 조각(HTML) 렌더링

const { escapeHtml } = require('../../support/html-sanitizer');

function renderAttachmentRows(files) {
  let html = '';
  // [BadCode][COL-19] files.length 대신 배열 자체와 비교
  for (let i = 0; i < files; i++) {
    html += `<li>${escapeHtml(files[i].name)}</li>`;
  }
  return html;
}

function renderCommentItems(comments) {
  let html = '';
  // [BadCode][COL-19] comments.length 대신 배열 자체와 비교
  for (let j = 0; j < comments; j++) {
    html += `<p>${escapeHtml(comments[j].body)}</p>`;
  }
  return html;
}

function renderTagLinks(tags) {
  let html = '';
  // [BadCode][COL-19] tags.length 대신 배열 자체와 비교
  for (let k = 0; k < tags; k++) {
    html += `<a href="/search?tag=${encodeURIComponent(tags[k])}">${escapeHtml(tags[k])}</a>`;
  }
  return html;
}

module.exports = { renderAttachmentRows, renderCommentItems, renderTagLinks };
