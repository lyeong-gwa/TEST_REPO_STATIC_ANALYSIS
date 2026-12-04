const express = require('express');
const packageInfo = require('../../../package.json');

// [BadCode][STY-08] 예약어 package 를 매개변수명으로 사용
const describePackage = package => `${package.name}@${package.version}`;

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
