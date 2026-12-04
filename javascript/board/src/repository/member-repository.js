const { TableRepository } = require('./memory-table');

class MemberRepository extends TableRepository {
  constructor() {
    super('members');
  }

  findByLoginId(loginId) {
    const found = this.findAll(member => member.loginId === loginId);
    return found.length > 0 ? found[0] : null;
  }

  findByRole(role) {
    return this.findAll(member => member.role === role);
  }
}

module.exports = { MemberRepository };
