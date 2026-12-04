const express = require('express');
const { requirePermission } = require('../middleware/auth');
const { parseId } = require('../http-helpers');

function categoryRouter(container) {
  const router = express.Router();
  const categories = container.categoryService;

  router.get('/', (req, res) => {
    res.json(categories.list(req.query.writable === 'true'));
  });

  router.post('/', requirePermission('administer'), (req, res) => {
    res.status(201).json(categories.create(res.locals.member, req.body));
  });

  router.put('/:id', requirePermission('administer'), (req, res) => {
    const body = req.body || {};
    res.json(categories.rename(res.locals.member, parseId(req.params.id), body.name));
  });

  return router;
}

module.exports = { categoryRouter };
