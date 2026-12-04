// 게시글 본문 출력용 HTML 처리

const ENTITIES = Object.freeze({
  '&': '&amp;',
  '<': '&lt;',
  '>': '&gt;',
  '"': '&quot;',
  "'": '&#39;'
});

function escapeHtml(text) {
  return String(text).replace(/[&<>"']/g, ch => ENTITIES[ch]);
}

function stripTags(html) {
  return String(html).replace(/<[^>]*>/g, '');
}

function sanitize(html) {
  return escapeHtml(stripTags(html));
}

function containsScript(html) {
  const lower = String(html).toLowerCase();
  // [BadCode][API-05] indexOf 결과를 0 초과로 비교 (맨 앞 일치를 놓침)
  return lower.indexOf('<script') > 0 || lower.indexOf('javascript:') >= 0;
}

module.exports = { escapeHtml, stripTags, sanitize, containsScript };
