const express = require('express');
const packageInfo = require('../../../package.json');

// [GoodCode][STY-08] 예약어(package) 대신 info 를 매개변수명으로 사용
const describePackage = info => `${info.name}@${info.version}`;

function healthRouter(container) {
  const router = express.Router();
  router.get('/', (req, res) => {
    res.json({
      status: 'UP',
      name: packageInfo.name,
      version: packageInfo.version,
      build: describePackage(packageInfo),
      uptimeSeconds: Math.round(process.uptime()),
      posts: container.postRepository.count(),
      requestId: req.id
    });
  });
  return router;
}

module.exports = { healthRouter };
