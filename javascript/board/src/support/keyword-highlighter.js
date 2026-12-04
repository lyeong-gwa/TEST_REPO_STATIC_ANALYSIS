const { escapeHtml } = require('./html-sanitizer');

function escapeRegExp(text) {
  return text.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
}

/**
 * 검색 결과 미리보기에서 검색어를 <mark> 로 감싼다. 본문은 먼저 escape 한다.
 */
function highlight(text, keyword) {
  const safe = escapeHtml(text);
  if (!keyword) {
    return safe;
  }
  const pattern = new RegExp(escapeRegExp(escapeHtml(keyword)), 'gi');
  return safe.replace(pattern, found => `<mark>${found}</mark>`);
}

module.exports = { highlight };
