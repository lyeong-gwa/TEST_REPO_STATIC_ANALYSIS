const express = require('express');
const { adminIpFilter } = require('../middleware/admin-ip');
const { requirePermission } = require('../middleware/auth');
const { parseId, toMemberResponse, toPostSummary } = require('../http-helpers');
const { parsePositiveInt } = require('../../support/paging');
const { InvalidInputError } = require('../../service/errors');

const STATUS_CODE_PATTERN = /^[DPHX]$/;

function runMaintenance(container, action) {
  let result;
  // [GoodCode][CTL-03] 알 수 없는 작업은 마지막 default 에서 거절
  switch (action) {
    case 'flush-views':
      result = { flushed: container.viewCountBuffer.flush() };
      break;
    case 'purge-sessions':
      result = { purged: container.memberService.purgeExpiredSessions() };
      break;
    default:
      throw new InvalidInputError(`알 수 없는 작업입니다: ${action}`);
  }
  return result;
}

function reportFilter(query) {
  const filter = {};
  if (typeof query.status === 'string') {
    if (!STATUS_CODE_PATTERN.test(query.status)) {
      throw new InvalidInputError(`알 수 없는 상태 코드입니다: ${query.status}`);
    }
    filter.status = query.status;
  }
  if (query.categoryId) {
    filter.categoryId = parseId(query.categoryId);
  }
  return filter;
}

function adminRouter(container) {
  const router = express.Router();
  router.use(adminIpFilter(container.adminNetworks), requirePermission('moderate'));

  router.get('/stats', (req, res) => {
    res.json(Object.assign(container.statisticsService.summary(), { requestId: req.id }));
  });

  router.get('/audit', (req, res) => {
    res.json(container.auditService.recent(parsePositiveInt(req.query.limit, 50)));
  });

  router.put('/posts/:id/status', (req, res) => {
    const body = req.body || {};
    const post = container.postService.changeStatus(res.locals.member, parseId(req.params.id), body.status);
    res.json(toPostSummary(post));
  });

  router.put('/members/:id/role', (req, res) => {
    const body = req.body || {};
    const member = container.memberService.changeRole(res.locals.member, parseId(req.params.id), body.role);
    res.json(toMemberResponse(member));
  });

  router.post('/members/:id/deactivate', (req, res) => {
    const member = container.memberService.deactivate(res.locals.member, parseId(req.params.id));
    res.json(toMemberResponse(member));
  });

  router.get('/reports/posts', (req, res) => {
    const report = container.reportService.build(req.query.format || 'csv', reportFilter(req.query));
    res.type(report.contentType).send(report.body);
  });

  router.post('/banned-patterns', requirePermission('administer'), (req, res) => {
    const body = req.body || {};
    res.status(201).json({ count: container.contentPolicy.addBannedPattern(body.pattern) });
  });

  router.post('/webhooks', requirePermission('administer'), (req, res) => {
    const body = req.body || {};
    res.status(201).json({ webhooks: container.notificationService.registerWebhook(body.url) });
  });

  router.post('/maintenance/:action', requirePermission('administer'), (req, res) => {
    res.json(runMaintenance(container, req.params.action));
  });

  return router;
}

module.exports = { adminRouter };
