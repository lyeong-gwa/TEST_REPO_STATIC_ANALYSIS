"""게시판 서비스 예외 계층."""


class BoardError(Exception):
    """게시판 업무 오류의 기본 클래스."""

    status_code = 400
    error_code = "BOARD_ERROR"

    def __init__(self, message, detail=None):
        """메시지와 부가 정보를 보관한다."""
        super().__init__(message)
        self.message = message
        self.detail = detail

    def to_dict(self):
        """응답 본문으로 쓸 사전을 만든다."""
        body = {"error": self.error_code, "message": self.message}
        if self.detail:
            body["detail"] = self.detail
        return body


class InvalidInputError(BoardError):
    """입력값 검증에 실패했을 때 쓴다."""

    status_code = 400
    error_code = "INVALID_INPUT"


class UnauthorizedError(BoardError):
    """로그인이 필요하거나 인증에 실패했을 때 쓴다."""

    status_code = 401
    error_code = "UNAUTHORIZED"


class ForbiddenError(BoardError):
    """권한이 없는 작업을 시도했을 때 쓴다."""

    status_code = 403
    error_code = "FORBIDDEN"


class NotFoundError(BoardError):
    """대상을 찾을 수 없을 때 쓴다."""

    status_code = 404
    error_code = "NOT_FOUND"


class DuplicateError(BoardError):
    """이미 존재하는 값으로 등록하려 할 때 쓴다."""

    status_code = 409
    error_code = "DUPLICATE"


# [GoodCode][DOC-04] 클래스 Docstring 을 추가함
class StorageError(BoardError):
    """첨부파일 저장소 입출력 오류에 쓴다."""

    status_code = 500
    error_code = "STORAGE_ERROR"
