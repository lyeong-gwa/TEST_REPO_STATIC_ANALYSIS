const { BoardError } = require('../../service/errors');
const logger = require('../../support/logger');

function notFoundHandler() {
  return (req, res) => {
    res.status(404).json({
      code: 'NOT_FOUND',
      message: `${req.method} ${req.originalUrl} 경로가 없습니다.`,
      requestId: req.id
    });
  };
}

function statusOf(err) {
  if (err instanceof BoardError) {
    return err.status;
  }
  return Number.isInteger(err.status) ? err.status : 500;
}

function codeOf(err, status) {
  if (err instanceof BoardError) {
    return err.code;
  }
  return status >= 500 ? 'INTERNAL_ERROR' : 'BAD_REQUEST';
}

// Express 오류 처리 미들웨어 (인자 4개가 필요하다)
function errorHandler() {
  return (err, req, res, next) => {
    if (res.headersSent) {
      next(err);
      return;
    }
    const status = statusOf(err);
    if (status >= 500) {
      logger.error('request failed', { id: req.id, message: err.message, stack: err.stack });
    }
    res.status(status).json({
      code: codeOf(err, status),
      message: status >= 500 ? '서버 오류가 발생했습니다.' : err.message,
      requestId: req.id
    });
  };
}

module.exports = { notFoundHandler, errorHandler };
