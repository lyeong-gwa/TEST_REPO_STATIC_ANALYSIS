// 게시글 처리 플러그인 등록부

const hitCounter = require('./hit-counter');
const spamFilter = require('./spam-filter');
const postSlug = require('./post-slug');

const PLUGINS = { hitCounter, spamFilter, postSlug };

function pluginNames() {
  return Object.keys(PLUGINS);
}

function runPlugin(name, post) {
  const plugin = PLUGINS[name];
  if (!plugin) {
    throw new Error(`unknown plugin: ${name}`);
  }
  return plugin(post);
}

module.exports = { pluginNames, runPlugin };
