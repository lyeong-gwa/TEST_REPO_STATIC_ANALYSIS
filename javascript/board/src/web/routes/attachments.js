const express = require('express');
const { requireMember } = require('../middleware/auth');
const { parseId, toAttachmentResponse } = require('../http-helpers');

function attachmentRouter(container) {
  const router = express.Router();
  const attachments = container.attachmentService;

  // 업로드는 JSON { fileName, contentType, dataBase64 } 로 받는다 (외부 multipart 라이브러리 없이)
  router.post('/posts/:postId/attachments', requireMember(), (req, res) => {
    const attachment = attachments.store(res.locals.member, parseId(req.params.postId), req.body);
    res.status(201).json(toAttachmentResponse(attachment));
  });

  router.get('/posts/:postId/attachments', (req, res) => {
    const list = attachments.listForPost(parseId(req.params.postId));
    res.json(list.map(attachment => toAttachmentResponse(attachment)));
  });

  router.get('/attachments/:id', (req, res, next) => {
    const opened = attachments.open(parseId(req.params.id));
    res.type(opened.attachment.contentType);
    res.setHeader('Content-Disposition', `attachment; filename*=UTF-8''${encodeURIComponent(opened.attachment.originalName)}`);
    res.sendFile(opened.filePath, error => {
      if (error) {
        next(error);
      }
    });
  });

  router.delete('/attachments/:id', requireMember(), (req, res) => {
    const removed = attachments.remove(res.locals.member, parseId(req.params.id));
    res.json(toAttachmentResponse(removed));
  });

  return router;
}

module.exports = { attachmentRouter };
