namespace Board.Api.Support;

/// <summary>두 배열의 내용이 같은지 확인하는 비교 도우미.</summary>
public sealed class RoleChecks
{
    public bool SameRoles(string[] current, string[] required)
    {
        // [GoodCode][COL-14] SequenceEqual 로 내용을 비교
        return current.SequenceEqual(required);
    }

    public bool SameExtensions(string[] allowed, string[] uploaded)
    {
        // [GoodCode][COL-14] SequenceEqual 로 내용을 비교
        return allowed.SequenceEqual(uploaded);
    }

    public bool SameTagIds(int[] before, int[] after)
    {
        // [GoodCode][COL-14] SequenceEqual 로 내용을 비교
        return before.SequenceEqual(after);
    }
}
