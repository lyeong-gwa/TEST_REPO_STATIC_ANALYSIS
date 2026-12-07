namespace Board.Api.Support;

/// <summary>회원·카테고리·태그 이름 조회용 메모리 캐시.</summary>
public sealed class NameCache
{
    private readonly Dictionary<long, string> _memberNames = new();
    private readonly Dictionary<string, string> _categoryNames = new();
    private readonly Dictionary<string, int> _tagCounts = new();

    public void RegisterMember(long memberId, string nickname)
    {
        _memberNames[memberId] = nickname;
    }

    public void RegisterCategory(string code, string name)
    {
        _categoryNames[code] = name;
    }

    public void CountTag(string tag)
    {
        _tagCounts[tag] = TagCount(tag) + 1;
    }

    public string? MemberName(long memberId)
    {
        // [GoodCode][COL-20] TryGetValue 로 한 번만 검색
        if (_memberNames.TryGetValue(memberId, out string? nickname))
        {
            return nickname;
        }
        return null;
    }

    public string CategoryName(string code)
    {
        // [GoodCode][COL-20] TryGetValue 로 한 번만 검색
        if (_categoryNames.TryGetValue(code, out string? name))
        {
            return name;
        }
        return code;
    }

    public int TagCount(string tag)
    {
        // [GoodCode][COL-20] TryGetValue 로 한 번만 검색
        if (_tagCounts.TryGetValue(tag, out int count))
        {
            return count;
        }
        return 0;
    }
}
