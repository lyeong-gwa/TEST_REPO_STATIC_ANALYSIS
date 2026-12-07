namespace Board.Api.Support;

/// <summary>두 배열의 내용이 같은지 확인하는 비교 도우미.</summary>
public sealed class RoleChecks
{
    public bool SameRoles(string[] current, string[] required)
    {
        // [BadCode][COL-14] 배열의 Equals 는 내용이 아니라 참조만 비교
        return current.Equals(required);
    }

    public bool SameExtensions(string[] allowed, string[] uploaded)
    {
        // [BadCode][COL-14] 배열의 Equals 는 내용이 아니라 참조만 비교
        return allowed.Equals(uploaded);
    }

    public bool SameTagIds(int[] before, int[] after)
    {
        // [BadCode][COL-14] 배열의 Equals 는 내용이 아니라 참조만 비교
        return before.Equals(after);
    }
}
