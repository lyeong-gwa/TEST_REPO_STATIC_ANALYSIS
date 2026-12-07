const express = require('express');
const { requireMember } = require('../middleware/auth');
// [BadCode][BLK-11][BLK-17] require 했지만 사용하지 않는 변수
const logger = require('../../support/logger');
const { parseId, toCommentResponse, toCommentThread } = require('../http-helpers');

function commentRouter(container) {
  const router = express.Router();
  const comments = container.commentService;

  router.get('/posts/:postId/comments', (req, res) => {
    const threads = comments.listForPost(parseId(req.params.postId));
    res.json(threads.map(thread => toCommentThread(thread)));
  });

  router.post('/posts/:postId/comments', requireMember(), (req, res) => {
    const comment = comments.add(res.locals.member, parseId(req.params.postId), req.body);
    res.status(201).json(toCommentResponse(comment));
  });

  router.delete('/comments/:id', requireMember(), (req, res) => {
    const comment = comments.remove(res.locals.member, parseId(req.params.id));
    res.json(toCommentResponse(comment));
  });

  return router;
}

module.exports = { commentRouter };
