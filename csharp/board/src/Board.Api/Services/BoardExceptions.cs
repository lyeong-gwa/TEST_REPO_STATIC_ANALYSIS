namespace Board.Api.Services;

/// <summary>사용자에게 그대로 보여 줄 수 있는 업무 오류. Status 는 HTTP 상태 코드.</summary>
public class BoardException : Exception
{
    public BoardException(string code, string message, int status)
        : base(message)
    {
        Code = code;
        Status = status;
    }

    public BoardException(string code, string message, int status, Exception inner)
        : base(message, inner)
    {
        Code = code;
        Status = status;
    }

    public string Code { get; }

    public int Status { get; }
}

public sealed class NotFoundException : BoardException
{
    public NotFoundException(string message)
        : base("NOT_FOUND", message, 404)
    {
        Hint = "요청한 대상을 찾을 수 없습니다.";
    }

    public string Hint { get; }
}

public sealed class ForbiddenException : BoardException
{
    public ForbiddenException(string message)
        : base("FORBIDDEN", message, 403)
    {
        Hint = "권한을 확인하세요.";
    }

    public string Hint { get; }
}

public sealed class InvalidInputException : BoardException
{
    public InvalidInputException(string message)
        : base("INVALID_INPUT", message, 400)
    {
        Hint = "입력 값을 확인하세요.";
    }

    public string Hint { get; }
}

public sealed class DuplicateException : BoardException
{
    public DuplicateException(string message)
        : base("DUPLICATE", message, 409)
    {
        Hint = "이미 존재합니다.";
    }

    public string Hint { get; }
}

public sealed class StorageException : BoardException
{
    public StorageException(string message, Exception inner)
        : base("STORAGE_ERROR", message, 500, inner)
    {
        Hint = "잠시 후 다시 시도하세요.";
    }

    public string Hint { get; }
}
