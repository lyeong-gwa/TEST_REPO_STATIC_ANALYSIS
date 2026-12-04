const { hasPermission } = require('../../domain/member');
const { UnauthorizedError, ForbiddenError } = require('../../service/errors');

const BEARER_PATTERN = /^Bearer\s+(\S+)$/;

// Authorization: Bearer <token> 이 있으면 로그인 회원을 res.locals.member 에 둔다
function authenticate(memberService) {
  return (req, res, next) => {
    const match = BEARER_PATTERN.exec(req.get('Authorization') || '');
    res.locals.token = match ? match[1] : null;
    res.locals.member = match ? memberService.authenticate(match[1]) : null;
    next();
  };
}

function requireMember() {
  return (req, res, next) => {
    if (!res.locals.member) {
      next(new UnauthorizedError(`${req.method} ${req.originalUrl} 은(는) 로그인이 필요합니다.`));
      return;
    }
    next();
  };
}

function requirePermission(permission) {
  return (req, res, next) => {
    const member = res.locals.member;
    if (!member) {
      next(new UnauthorizedError(`${req.method} ${req.originalUrl} 은(는) 로그인이 필요합니다.`));
      return;
    }
    if (!hasPermission(member.role, permission)) {
      next(new ForbiddenError(`${permission} 권한이 필요합니다.`));
      return;
    }
    next();
  };
}

module.exports = { authenticate, requireMember, requirePermission };
