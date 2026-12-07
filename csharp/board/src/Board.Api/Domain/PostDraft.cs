namespace Board.Api.Domain;

/// <summary>임시저장 중인 게시글의 태그·첨부 이름·편집 횟수.</summary>
public sealed class PostDraft
{
    private readonly List<string> _tags = new();
    private readonly List<string> _attachmentNames = new();
    private readonly Dictionary<string, int> _counters = new();

    public int TagTotal => _tags.Count;

    public int AttachmentTotal => _attachmentNames.Count;

    public int CounterTotal => _counters.Count;

    public void AddTag(string tag)
    {
        _tags.Add(tag);
    }

    public void AddAttachment(string name)
    {
        _attachmentNames.Add(name);
    }

    public void Count(string key)
    {
        _counters[key] = _counters.GetValueOrDefault(key) + 1;
    }

    // [BadCode][OOP-20] 내부 태그 목록을 그대로 반환 - 호출한 쪽에서 수정 가능
    public List<string> GetTags()
    {
        return _tags;
    }

    // [BadCode][OOP-20] 내부 첨부 이름 목록을 그대로 반환 - 호출한 쪽에서 수정 가능
    public List<string> GetAttachmentNames()
    {
        return _attachmentNames;
    }

    // [BadCode][OOP-20] 내부 집계 사전을 그대로 반환 - 호출한 쪽에서 수정 가능
    public Dictionary<string, int> GetCounters()
    {
        return _counters;
    }
}

/// <summary>임시저장 글에 기본 값을 채워 넣는다.</summary>
public static class DraftDefaults
{
    public static void Apply(PostDraft draft)
    {
        List<string> tags = draft.GetTags();
        tags.Add("임시저장");
        List<string> files = draft.GetAttachmentNames();
        files.Add("readme.txt");
        Dictionary<string, int> counters = draft.GetCounters();
        counters.Add("defaults", 1);
    }
}
