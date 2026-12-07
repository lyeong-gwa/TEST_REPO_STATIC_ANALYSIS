// 게시글 처리 플러그인 등록부
export interface PluginPost {
  id: number;
  title: string;
  hits: number;
}

const hitCounter = require('./hit-counter');
const spamFilter = require('./spam-filter');
const postSlug = require('./post-slug');

const PLUGINS: Record<string, unknown> = { hitCounter, spamFilter, postSlug };

export function pluginNames(): string[] {
  return Object.keys(PLUGINS);
}

export function runPlugin(name: string, post: PluginPost): unknown {
  const plugin = PLUGINS[name];
  if (typeof plugin !== 'function') {
    throw new Error(`plugin is not callable: ${name}`);
  }
  return plugin(post);
}
