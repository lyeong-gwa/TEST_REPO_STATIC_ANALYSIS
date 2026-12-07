namespace Board.Api.Domain;

/// <summary>게시글을 식별하는 키.</summary>
public sealed class PostKey : IEquatable<PostKey>
{
    public PostKey(long postId)
    {
        PostId = postId;
    }

    public long PostId { get; }

    public bool Equals(PostKey? other)
    {
        return other != null && PostId == other.PostId;
    }

    public override bool Equals(object? obj)
    {
        // [GoodCode][OOP-55] PostKey 로 변환하여 Equals(PostKey) 호출
        return Equals(obj as PostKey);
    }

    public override int GetHashCode()
    {
        return PostId.GetHashCode();
    }
}

/// <summary>댓글을 식별하는 키.</summary>
public sealed class CommentKey : IEquatable<CommentKey>
{
    public CommentKey(long postId, long commentId)
    {
        PostId = postId;
        CommentId = commentId;
    }

    public long PostId { get; }

    public long CommentId { get; }

    public bool Equals(CommentKey? other)
    {
        return other != null && PostId == other.PostId && CommentId == other.CommentId;
    }

    public override bool Equals(object? obj)
    {
        // [GoodCode][OOP-55] CommentKey 로 변환하여 Equals(CommentKey) 호출
        return Equals(obj as CommentKey);
    }

    public override int GetHashCode()
    {
        return HashCode.Combine(PostId, CommentId);
    }
}

/// <summary>첨부파일을 식별하는 키.</summary>
public sealed class AttachmentKey : IEquatable<AttachmentKey>
{
    public AttachmentKey(string storedName)
    {
        StoredName = storedName;
    }

    public string StoredName { get; }

    public bool Equals(AttachmentKey? other)
    {
        return other != null && StoredName == other.StoredName;
    }

    public override bool Equals(object? obj)
    {
        // [GoodCode][OOP-55] AttachmentKey 로 변환하여 Equals(AttachmentKey) 호출
        return Equals(obj as AttachmentKey);
    }

    public override int GetHashCode()
    {
        return StoredName.GetHashCode();
    }
}

/// <summary>회원을 식별하는 키.</summary>
public sealed class MemberKey
{
    public MemberKey(string loginId)
    {
        LoginId = loginId;
    }

    public string LoginId { get; }

    public override bool Equals(object? obj)
    {
        // [GoodCode][OOP-23] as 로 안전하게 변환
        MemberKey? other = obj as MemberKey;
        return other != null && LoginId == other.LoginId;
    }

    public override int GetHashCode()
    {
        return LoginId.GetHashCode();
    }
}

/// <summary>태그를 식별하는 키.</summary>
public sealed class TagKey
{
    public TagKey(string name)
    {
        Name = name;
    }

    public string Name { get; }

    public override bool Equals(object? obj)
    {
        // [GoodCode][OOP-23] as 로 안전하게 변환
        TagKey? other = obj as TagKey;
        return other != null && Name == other.Name;
    }

    public override int GetHashCode()
    {
        return Name.GetHashCode();
    }
}

/// <summary>카테고리를 식별하는 키.</summary>
public sealed class CategoryKey
{
    public CategoryKey(string code)
    {
        Code = code;
    }

    public string Code { get; }

    public override bool Equals(object? obj)
    {
        // [GoodCode][OOP-23] as 로 안전하게 변환
        CategoryKey? other = obj as CategoryKey;
        return other != null && Code == other.Code;
    }

    public override int GetHashCode()
    {
        return Code.GetHashCode();
    }
}
