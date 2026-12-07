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

    // [GoodCode][OOP-20] 태그 목록의 복사본을 반환
    public List<string> GetTags()
    {
        return new List<string>(_tags);
    }

    // [GoodCode][OOP-20] 첨부 이름 목록의 복사본을 반환
    public List<string> GetAttachmentNames()
    {
        return new List<string>(_attachmentNames);
    }
