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
      // [GoodCode][BLK-10] throw 이전으로 로그를 이동
      this.logger.warn(`member not found: ${id}`);
      throw new NotFoundError('회원');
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
