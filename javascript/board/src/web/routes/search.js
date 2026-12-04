const express = require('express');
const { toPostSummary } = require('../http-helpers');

function toSearchHit(hit) {
  return { post: toPostSummary(hit.post), score: hit.score, snippet: hit.snippet };
}

function searchRouter(container) {
  const router = express.Router();

  router.get('/', (req, res) => {
    const result = container.searchService.search(req.query.q, req.query);
    res.json({
      keyword: result.keyword,
      page: result.page,
      size: result.size,
      total: result.total,
      items: result.items.map(hit => toSearchHit(hit))
    });
  });

  return router;
}

module.exports = { searchRouter };
