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
        // [BadCode][OOP-55] 형변환 없이 자기 자신을 재귀 호출
        return Equals(obj);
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
        // [BadCode][OOP-55] 형변환 없이 자기 자신을 재귀 호출
        return Equals(obj);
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
        // [BadCode][OOP-55] 형변환 없이 자기 자신을 재귀 호출
        return Equals(obj);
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
        // [BadCode][OOP-23] 타입 확인 없이 캐스팅
        MemberKey other = (MemberKey)obj;
        return LoginId == other.LoginId;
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
        // [BadCode][OOP-23] 타입 확인 없이 캐스팅
        TagKey other = (TagKey)obj;
        return Name == other.Name;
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
        // [BadCode][OOP-23] 타입 확인 없이 캐스팅
        CategoryKey other = (CategoryKey)obj;
        return Code == other.Code;
    }

    public override int GetHashCode()
    {
        return Code.GetHashCode();
    }
}
