// 목록 화면 조각(HTML) 렌더링

const { escapeHtml } = require('../../support/html-sanitizer');

function renderAttachmentRows(files) {
  let html = '';
  // [GoodCode][COL-19] length 와 비교
  for (let i = 0; i < files.length; i++) {
    html += `<li>${escapeHtml(files[i].name)}</li>`;
  }
  return html;
}

function renderCommentItems(comments) {
  let html = '';
  // [GoodCode][COL-19] length 와 비교
  for (let j = 0; j < comments.length; j++) {
    html += `<p>${escapeHtml(comments[j].body)}</p>`;
  }
  return html;
}

function renderTagLinks(tags) {
  let html = '';
  // [GoodCode][COL-19] length 와 비교
  for (let k = 0; k < tags.length; k++) {
    html += `<a href="/search?tag=${encodeURIComponent(tags[k])}">${escapeHtml(tags[k])}</a>`;
  }
  return html;
}

module.exports = { renderAttachmentRows, renderCommentItems, renderTagLinks };
