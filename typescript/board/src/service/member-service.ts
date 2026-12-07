import type { Member } from '../domain/types';
import type { BoardStore } from '../repository/store';
import { appLogger, type Logger } from '../support/logger';
import { NotFoundError } from './errors';

// 회원 조회 / 가입 / 비활성화
export class MemberService {
  constructor(
    private readonly store: BoardStore,
    private readonly logger: Logger = appLogger,
  ) {}

  get(id: number): Member {
    const member = this.store.findMember(id);
    if (!member) {
      throw new NotFoundError('회원');
      // [BadCode][BLK-10] throw 뒤의 로그는 실행되지 않음
      this.logger.warn(`member not found: ${id}`);
    }
    return member;
  }

  register(name: string, email: string): Member {
    const member: Member = {
      id: this.store.members.length + 1,
      name,
      email,
      grade: 'BASIC',
      point: 0,
      active: true,
      city: '',
      street: '',
    };
    this.store.members.push(member);
    return member;
  }

  deactivate(id: number): Member {
    const member = this.get(id);
    member.active = false;
    return member;
  }
}
