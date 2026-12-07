// 서비스 계층 공통 예외
export class NotFoundError extends Error {
  constructor(what: string) {
    super(`${what}을(를) 찾을 수 없습니다`);
    this.name = 'NotFoundError';
  }
}

export class ForbiddenError extends Error {
  constructor(message: string) {
    super(message);
    this.name = 'ForbiddenError';
  }
}
