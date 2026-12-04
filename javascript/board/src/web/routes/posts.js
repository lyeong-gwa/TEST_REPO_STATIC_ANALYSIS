const express = require('express');
const { requireMember } = require('../middleware/auth');
const { parseId, toPostSummary, toPostDetail, toPage } = require('../http-helpers');

function postRouter(container) {
  const router = express.Router();
  const posts = container.postService;

  router.get('/', (req, res) => {
    const categoryId = req.query.categoryId ? parseId(req.query.categoryId) : null;
    res.json(toPage(posts.list(req.query, categoryId), toPostSummary));
  });

  router.get('/:id', (req, res) => {
    const post = posts.get(parseId(req.params.id), res.locals.member);
    res.json(toPostDetail(post, posts.viewCountOf(post)));
  });

  router.post('/', requireMember(), (req, res) => {
    const post = posts.create(res.locals.member, req.body);
    res.status(201).location(`/api/posts/${post.id}`).json(toPostDetail(post, post.viewCount));
  });

  router.put('/:id', requireMember(), (req, res) => {
    const post = posts.update(res.locals.member, parseId(req.params.id), req.body);
    res.json(toPostDetail(post, posts.viewCountOf(post)));
  });

  router.delete('/:id', requireMember(), (req, res) => {
    posts.remove(res.locals.member, parseId(req.params.id));
    res.status(204).end();
  });

  router.post('/:id/like', requireMember(), (req, res) => {
    const post = posts.like(res.locals.member, parseId(req.params.id));
    res.json({ id: post.id, likeCount: post.likeCount });
  });

  return router;
}

module.exports = { postRouter };
