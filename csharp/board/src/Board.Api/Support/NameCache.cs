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
        // [BadCode][COL-20] ContainsKey 로 확인한 뒤 인덱서로 한 번 더 검색
        if (_memberNames.ContainsKey(memberId))
        {
            return _memberNames[memberId];
        }
        return null;
    }

    public string CategoryName(string code)
    {
        // [BadCode][COL-20] ContainsKey 로 확인한 뒤 인덱서로 한 번 더 검색
        if (_categoryNames.ContainsKey(code))
        {
            return _categoryNames[code];
        }
        return code;
    }

    public int TagCount(string tag)
    {
        // [BadCode][COL-20] ContainsKey 로 확인한 뒤 인덱서로 한 번 더 검색
        if (_tagCounts.ContainsKey(tag))
        {
            return _tagCounts[tag];
        }
        return 0;
    }
}
