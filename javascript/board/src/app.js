const express = require('express');
const { requestContext, accessLog } = require('./web/middleware/request-context');
const { authenticate } = require('./web/middleware/auth');
const { notFoundHandler, errorHandler } = require('./web/middleware/error-handler');
const { healthRouter } = require('./web/routes/health');
const { memberRouter } = require('./web/routes/members');
const { postRouter } = require('./web/routes/posts');
const { commentRouter } = require('./web/routes/comments');
const { categoryRouter } = require('./web/routes/categories');
const { attachmentRouter } = require('./web/routes/attachments');
const { searchRouter } = require('./web/routes/search');
const { adminRouter } = require('./web/routes/admin');

const BODY_LIMIT = '15mb';

function createApp(container) {
  const app = express();
  app.disable('x-powered-by');
  app.set('trust proxy', 'loopback');

  app.use(requestContext());
  app.use(accessLog());
  app.use(express.json({ limit: BODY_LIMIT }));
  app.use(authenticate(container.memberService));

  app.use('/health', healthRouter(container));
  app.use('/api/members', memberRouter(container));
  app.use('/api/posts', postRouter(container));
  app.use('/api/categories', categoryRouter(container));
  app.use('/api/search', searchRouter(container));
  app.use('/api/admin', adminRouter(container));
  app.use('/api', commentRouter(container));
  app.use('/api', attachmentRouter(container));

  app.use(notFoundHandler());
  app.use(errorHandler());
  return app;
}

module.exports = { createApp };
