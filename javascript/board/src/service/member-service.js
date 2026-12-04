const crypto = require('node:crypto');
const { Member, MemberRole, hasPermission } = require('../domain/member');
const { hashPassword, verifyPassword } = require('../support/password-hasher');
const { isExpired } = require('../support/date-utils');
const { isBlank } = require('../support/text-utils');
const logger = require('../support/logger');
const {
  InvalidInputError,
  DuplicateError,
  NotFoundError,
  UnauthorizedError,
  ForbiddenError
} = require('./errors');

const LOGIN_ID_PATTERN = /^[a-z0-9_]{4,20}$/;
const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
const PASSWORD_MIN_LENGTH = 8;

/**
 * 회원 가입, 로그인(토큰 세션), 권한 관리.
 */
class MemberService {
  constructor(deps) {
    this.members = deps.memberRepository;
    this.audit = deps.auditService;
    this.sessionTtlMs = deps.sessionTtlMs;
    this.clock = deps.clock || Date.now;
    this.sessions = new Map();
  }

  join(input) {
    const source = input || {};
    this.validateJoin(source);
    if (this.members.findByLoginId(source.loginId)) {
      throw new DuplicateError('이미 사용 중인 아이디입니다.');
    }
    const member = this.members.insert(new Member({
      loginId: source.loginId,
      nickname: source.nickname,
      email: source.email,
      passwordHash: hashPassword(source.password),
      role: MemberRole.USER
    }));
    this.audit.record({ actorId: member.id, action: 'MEMBER_JOIN', target: member.loginId, source: 'member-service' });
    return member;
  }

  validateJoin(source) {
    if (typeof source.loginId !== 'string' || !LOGIN_ID_PATTERN.test(source.loginId)) {
      throw new InvalidInputError('아이디는 영문 소문자, 숫자, _ 로 4~20자여야 합니다.');
    }
    if (isBlank(source.nickname)) {
      throw new InvalidInputError('닉네임을 입력하세요.');
    }
    // [GoodCode][CTL-16] 라벨 없이 if 문으로 검사
    if (typeof source.email !== 'string' || !EMAIL_PATTERN.test(source.email)) {
      throw new InvalidInputError('이메일 형식이 올바르지 않습니다.');
    }
    if (typeof source.password !== 'string' || source.password.length < PASSWORD_MIN_LENGTH) {
      throw new InvalidInputError(`비밀번호는 ${PASSWORD_MIN_LENGTH}자 이상이어야 합니다.`);
    }
  }

  login(loginId, password, clientIp) {
    // [GoodCode][API-01] console.log 대신 로거로 아이디만 기록 (비밀번호 출력 금지)
    logger.debug('login attempt', { loginId, clientIp });
    const member = this.members.findByLoginId(loginId);
    if (!member || !member.active || !verifyPassword(password, member.passwordHash)) {
      this.audit.record({ actorId: null, action: 'LOGIN_FAILED', target: String(loginId), clientIp, source: 'member-service' });
      throw new UnauthorizedError('아이디 또는 비밀번호가 올바르지 않습니다.');
    }
    const token = crypto.randomUUID();
    this.sessions.set(token, { memberId: member.id, issuedAt: this.clock() });
    this.audit.record({ actorId: member.id, action: 'LOGIN', target: member.loginId, clientIp, source: 'member-service' });
    return { token, member };
  }

  authenticate(token) {
    const session = this.sessions.get(token);
    if (!session) {
      return null;
    }
    if (isExpired(session.issuedAt, this.sessionTtlMs, this.clock())) {
      this.sessions.delete(token);
      return null;
    }
    const member = this.members.findById(session.memberId);
    return member && member.active ? member : null;
  }

  logout(token) {
    return this.sessions.delete(token);
  }

  purgeExpiredSessions() {
    const now = this.clock();
    let purged = 0;
    for (const [token, session] of this.sessions) {
      if (isExpired(session.issuedAt, this.sessionTtlMs, now)) {
        this.sessions.delete(token);
        purged += 1;
      }
    }
    return purged;
  }

  requireMember(id) {
    const member = this.members.findById(id);
    if (!member) {
      // [GoodCode][BLK-10] 로그를 throw 앞으로 옮겨 실제로 실행되게 함
      logger.warn('member not found', { id });
      throw new NotFoundError('회원');
    }
    return member;
  }

  canModerate(member) {
    // [GoodCode][STY-07] 비트 AND 대신 논리 연산자 && 로 조건 결합
    if (member.active && hasPermission(member.role, 'moderate')) {
      return true;
    }
    return false;
  }

  changeRole(admin, memberId, role) {
    if (!hasPermission(admin.role, 'administer')) {
      throw new ForbiddenError('권한 변경은 관리자만 할 수 있습니다.');
    }
    if (!Object.values(MemberRole).includes(role)) {
      throw new InvalidInputError(`알 수 없는 권한입니다: ${role}`);
    }
    const member = this.requireMember(memberId);
    member.role = role;
    this.members.save(member);
    this.audit.record({ actorId: admin.id, action: 'ROLE_CHANGE', target: `${member.loginId}:${role}`, source: 'member-service' });
    return member;
  }

  deactivate(admin, memberId) {
    if (!this.canModerate(admin)) {
      throw new ForbiddenError('회원 정지는 운영자만 할 수 있습니다.');
    }
    const member = this.requireMember(memberId);
    member.active = false;
    this.members.save(member);
    for (const [token, session] of this.sessions) {
      if (session.memberId === member.id) {
        this.sessions.delete(token);
      }
    }
    this.audit.record({ actorId: admin.id, action: 'MEMBER_DEACTIVATE', target: member.loginId, source: 'member-service' });
    return member;
  }

  list() {
    return this.members.findAll();
  }
}

module.exports = { MemberService };
