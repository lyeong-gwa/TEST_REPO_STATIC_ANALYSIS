const express = require('express');
const { requireMember } = require('../middleware/auth');
const { parseId, toMemberResponse } = require('../http-helpers');

function memberRouter(container) {
  const router = express.Router();
  const members = container.memberService;
  const notifications = container.notificationService;

  router.post('/', (req, res) => {
    const member = members.join(req.body);
    res.status(201).json(toMemberResponse(member));
  });

  router.post('/login', (req, res) => {
    const body = req.body || {};
    const result = members.login(body.loginId, body.password, req.ip);
    res.json({ token: result.token, member: toMemberResponse(result.member) });
  });

  router.post('/logout', requireMember(), (req, res) => {
    res.json({ loggedOut: members.logout(res.locals.token), requestId: req.id });
  });

  router.get('/me', requireMember(), (req, res) => {
    res.json(Object.assign(toMemberResponse(res.locals.member), { requestId: req.id }));
  });

  router.get('/me/notifications', requireMember(), (req, res) => {
    const unreadOnly = req.query.unread === 'true';
    res.json(notifications.listFor(res.locals.member.id, unreadOnly));
  });

  router.post('/me/notifications/:id/read', requireMember(), (req, res) => {
    res.json(notifications.markRead(res.locals.member.id, parseId(req.params.id)));
  });

  return router;
}

module.exports = { memberRouter };
