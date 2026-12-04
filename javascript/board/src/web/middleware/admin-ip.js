const { matchesAny } = require('../../support/ip-matcher');
const logger = require('../../support/logger');

// 관리자 API 는 허용된 대역에서만 접근할 수 있다
function adminIpFilter(networks) {
  return (req, res, next) => {
    const address = req.ip || req.socket.remoteAddress;
    if (matchesAny(address, networks)) {
      next();
      return;
    }
    logger.warn('admin access denied', { id: req.id, address });
    res.status(403).json({ code: 'FORBIDDEN_IP', message: '허용되지 않은 IP 입니다.', requestId: req.id });
  };
}

module.exports = { adminIpFilter };
