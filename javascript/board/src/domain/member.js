const { normalizeWhitespace } = require('../support/text-utils');

const MemberRole = Object.freeze({
  USER: 'USER',
  MANAGER: 'MANAGER',
  ADMIN: 'ADMIN'
});

// 역할별 권한 목록
const ROLE_PERMISSIONS = Object.freeze({
  USER: ['read', 'write'],
  MANAGER: ['read', 'write', 'moderate'],
  ADMIN: ['read', 'write', 'moderate', 'administer']
});

function hasPermission(role, permission) {
  const granted = ROLE_PERMISSIONS[role] || [];
  return granted.includes(permission);
}

/**
 * 회원.
 */
class Member {
  constructor(props) {
    const source = props || {};
    this.id = source.id || null;
    this.loginId = source.loginId;
    this.nickname = source.nickname || source.loginId;
    this.email = source.email;
    this.passwordHash = source.passwordHash;
    this.role = source.role || MemberRole.USER;
    this.active = source.active !== false;
    this.createdAt = source.createdAt || new Date();
  }

  get nickname() {
    return this.nicknameText;
  }

  set nickname(value) {
    // [GoodCode][FUN-03] setter 에서 반환문 제거
    this.nicknameText = normalizeWhitespace(value);
  }
}

module.exports = { Member, MemberRole, hasPermission };
