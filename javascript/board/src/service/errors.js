// 서비스 계층 예외. status 는 HTTP 응답 코드로 그대로 쓰인다.

class BoardError extends Error {
  constructor(message, status, code) {
    super(message);
    this.name = new.target.name;
    this.status = status;
    this.code = code;
  }
}

class InvalidInputError extends BoardError {
  constructor(message) {
    super(message, 400, 'INVALID_INPUT');
  }
}

class UnauthorizedError extends BoardError {
  constructor(message) {
    super(message, 401, 'UNAUTHORIZED');
  }
}

class ForbiddenError extends BoardError {
  constructor(message) {
    super(message, 403, 'FORBIDDEN');
  }
}

class NotFoundError extends BoardError {
  constructor(what) {
    super(`${what}을(를) 찾을 수 없습니다.`, 404, 'NOT_FOUND');
  }
}

class DuplicateError extends BoardError {
  constructor(message) {
    super(message, 409, 'DUPLICATE');
  }
}

class StorageError extends BoardError {
  constructor(message) {
    super(message, 500, 'STORAGE_ERROR');
  }
}

module.exports = {
  BoardError,
  InvalidInputError,
  UnauthorizedError,
  ForbiddenError,
  NotFoundError,
  DuplicateError,
  StorageError
};
