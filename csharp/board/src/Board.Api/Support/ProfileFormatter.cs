namespace Board.Api.Support;

/// <summary>회원 프로필 화면에 쓰는 문자열 가공 도우미.</summary>
public sealed class ProfileFormatter
{
    /// <summary>닉네임 길이. 닉네임이 없으면 0.</summary>
    public int NameLength(string? nickname)
    {
        try
        {
            return nickname!.Length;
        }
        // [BadCode][EXC-15] NullReferenceException 을 catch 로 받아 null 처리를 대신함
        catch (NullReferenceException)
        {
            return 0;
        }
    }

    /// <summary>아바타에 쓰는 이름의 첫 글자.</summary>
    public char Initial(string? name)
    {
        try
        {
            return name![0];
        }
        // [BadCode][EXC-15] NullReferenceException 을 catch 로 받아 null 처리를 대신함
        catch (NullReferenceException)
        {
            return '?';
        }
    }

    /// <summary>이메일의 도메인 부분.</summary>
    public string DomainOf(string? email)
    {
        try
        {
            return email!.Substring(email.IndexOf('@') + 1);
        }
        // [BadCode][EXC-15] NullReferenceException 을 catch 로 받아 null 처리를 대신함
        catch (NullReferenceException)
        {
            return "";
        }
    }

    /// <summary>본문에서 멘션(@)으로 시작하는 단어의 글자 수. resolve 가 false 이면 계산하지 않는다.</summary>
    public int MentionLength(string body, bool resolve)
    {
        string? mention = null;
        if (!resolve)
        {
            return 0;
        }
        // [BadCode][NUL-07] 항상 null 인 mention 을 역참조
        return mention.Length + body.Length;
    }

    public int CaptionLength(string title, bool resolve)
    {
        string? caption = null;
        if (!resolve)
        {
            return 0;
        }
        // [BadCode][NUL-07] 항상 null 인 caption 을 역참조
        return caption.Length + title.Length;
    }

    public int SignatureLength(string signature, bool resolve)
    {
        string? cleaned = null;
        if (!resolve)
        {
            return 0;
        }
        // [BadCode][NUL-07] 항상 null 인 cleaned 를 역참조
        return cleaned.Length + signature.Length;
    }

    /// <summary>별칭을 쓰도록 했으면 별칭 길이를, 아니면 로그인 ID 길이를 돌려준다.</summary>
    public int ShownNameLength(string loginId, string? alias, bool useAlias)
    {
        string? shown = null;
        if (useAlias)
        {
            shown = alias;
        }
        // [BadCode][NUL-08] useAlias 가 false 이면 shown 은 null 인데도 역참조
        return shown.Length;
    }

    public int ShownTitleLength(string title, string? subtitle, bool useSubtitle)
    {
        string? shown = null;
        if (useSubtitle)
        {
            shown = subtitle;
        }
        // [BadCode][NUL-08] useSubtitle 이 false 이면 shown 은 null 인데도 역참조
        return shown.Length;
    }

    public int ShownTagLength(string tag, string? alias, bool useAlias)
    {
        string? shown = null;
        if (useAlias)
        {
            shown = alias;
        }
        // [BadCode][NUL-08] useAlias 가 false 이면 shown 은 null 인데도 역참조
        return shown.Length;
    }
}
