import { test } from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import path from 'node:path';
import React from 'react';
import { registerAttachmentPanelApp } from '../src/web/angular/attachment-panel-app';
import { registerMemberAdminApp } from '../src/web/angular/member-admin-app';
import { registerPostListApp } from '../src/web/angular/post-list-app';
import { mountPostView } from '../src/web/client/post-view';
import { initBoardPage } from '../src/web/browser-main';
import { PostRow, CommentRow, FileRow } from '../src/web/client/board-rows';
import CommentBoxView from '../src/web/ui/comment-box-view';
import NotificationBellView from '../src/web/ui/notification-bell-view';
import PostListView from '../src/web/ui/post-list-view';
import { pluginNames } from '../src/plugins';

const scoreFormulas = require('../src/support/score-formulas');

function publicFile(...parts: string[]): string {
  return fs.readFileSync(path.join(process.cwd(), 'public', ...parts), 'utf8');
}

test('screen scripts register their controllers', () => {
  const names: string[] = [];
  const module = { controller: (name: string) => { names.push(name); return module; } };
  (globalThis as Record<string, unknown>).angular = { module: () => module };
  registerPostListApp();
  registerMemberAdminApp();
  registerAttachmentPanelApp();
  assert.equal(names.length, 15);
  assert.ok(names.includes('PostListCtrl') && names.includes('MemberListCtrl') && names.includes('FileListCtrl'));
  delete (globalThis as Record<string, unknown>).angular;
});

test('post view mounts a Vue instance', () => {
  const seen: string[] = [];
  class FakeVue {
    constructor(readonly options: { methods: Record<string, unknown> }) {
      seen.push(...Object.keys(options.methods));
    }
  }
  (globalThis as Record<string, unknown>).Vue = FakeVue;
  mountPostView();
  assert.deepEqual(seen, ['showTitle', 'showAuthor', 'countHit']);
  delete (globalThis as Record<string, unknown>).Vue;
  assert.equal(typeof initBoardPage, 'function');
});

test('react components build elements', () => {
  const row = new PostRow({ postId: 1, title: '제목', onDelete: () => undefined });
  assert.equal((row.render() as React.ReactElement).type, 'li');
  assert.equal(typeof new CommentRow({ commentId: 1, text: 't', onReport: () => undefined }).render, 'function');
  assert.equal(typeof new FileRow({ fileId: 1, name: 'n', onDownload: () => undefined }).render, 'function');
  assert.equal(new CommentBoxView({ maxLength: 10 }).state.draft, '');
  assert.equal(new NotificationBellView({ limit: 5 }).state.unread, 0);
  assert.equal(new PostListView({ pageSize: 10 }).state.page, 0);
});

test('public pages and plugins', () => {
  for (const page of ['post-list.html', 'member-admin.html', 'attachment-panel.html']) {
    assert.match(publicFile(page), /<li ng-repeat="item in items">/);
  }
  for (const view of ['board-list.html', 'post-form.html', 'search-form.html']) {
    assert.match(publicFile('views', view), /<ul id="[^"]+">/);
  }
  assert.deepEqual(pluginNames(), ['hitCounter', 'spamFilter', 'postSlug']);
  assert.equal(scoreFormulas.sumScores([1, 2, 3]), 6);
});
