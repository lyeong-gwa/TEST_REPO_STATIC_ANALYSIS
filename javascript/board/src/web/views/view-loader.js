// 서버 렌더링용 HTML 템플릿 로더 ({{이름}} 자리표시자 치환)

const fs = require('node:fs');
const path = require('node:path');

const PLACEHOLDER = /\{\{(\w+)\}\}/g;
const VIEW_NAMES = ['board-list', 'post-form', 'search-form'];

function loadView(name) {
  if (!VIEW_NAMES.includes(name)) {
    throw new Error(`unknown view: ${name}`);
  }
  return fs.readFileSync(path.join(__dirname, `${name}.html`), 'utf8');
}

function renderView(name, vars) {
  return loadView(name).replace(PLACEHOLDER, (placeholder, key) => {
    if (Object.hasOwn(vars, key)) {
      return String(vars[key]);
    }
    return placeholder;
  });
}

module.exports = { loadView, renderView, VIEW_NAMES };
