const crypto = require('node:crypto');
const logger = require('../../support/logger');

const REQUEST_ID_PATTERN = /^[\w-]{1,64}$/;

// 요청 ID 를 붙인다 (프록시가 넘긴 X-Request-Id 가 있으면 그대로 사용)
function requestContext() {
  return (req, res, next) => {
    const incoming = req.get('X-Request-Id');
    req.id = incoming && REQUEST_ID_PATTERN.test(incoming) ? incoming : crypto.randomUUID();
    res.setHeader('X-Request-Id', req.id);
    next();
  };
}

// 응답이 끝나면 접근 로그를 남긴다
function accessLog() {
  return (req, res, next) => {
    const started = process.hrtime.bigint();
    res.on('finish', () => {
      const elapsedMs = Number(process.hrtime.bigint() - started) / 1e6;
      logger.info('request', {
        id: req.id,
        method: req.method,
        path: req.originalUrl,
        status: res.statusCode,
        elapsedMs
      });
    });
    next();
  };
}

module.exports = { requestContext, accessLog };
