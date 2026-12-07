namespace Board.Api.Support;

/// <summary>회원 프로필 화면에 쓰는 문자열 가공 도우미.</summary>
public sealed class ProfileFormatter
{
    /// <summary>닉네임 길이. 닉네임이 없으면 0.</summary>
    public int NameLength(string? nickname)
    {
        // [GoodCode][EXC-15] null 여부를 먼저 검사
        if (nickname == null)
        {
            return 0;
        }
        return nickname.Length;
    }

    /// <summary>아바타에 쓰는 이름의 첫 글자.</summary>
    public char Initial(string? name)
    {
        // [GoodCode][EXC-15] null 이거나 빈 문자열인지 먼저 검사
        if (string.IsNullOrEmpty(name))
        {
            return '?';
        }
        return name[0];
    }

    /// <summary>이메일의 도메인 부분.</summary>
    public string DomainOf(string? email)
    {
        // [GoodCode][EXC-15] null 여부를 먼저 검사
        if (email == null)
        {
            return "";
        }
        return email.Substring(email.IndexOf('@') + 1);
    }

    /// <summary>본문에서 멘션(@)으로 시작하는 단어의 글자 수. resolve 가 false 이면 계산하지 않는다.</summary>
    public int MentionLength(string body, bool resolve)
    {
        // [GoodCode][NUL-07] mention 에 본문에서 뽑은 값을 대입
        string? mention = body.Split(' ').FirstOrDefault(word => word.StartsWith('@')) ?? "";
        if (!resolve)
        {
            return 0;
        }
        return mention.Length + body.Length;
    }

    public int CaptionLength(string title, bool resolve)
    {
        // [GoodCode][NUL-07] caption 에 제목을 대입
        string? caption = title.Trim();
        if (!resolve)
        {
            return 0;
        }
        return caption.Length + title.Length;
    }

    public int SignatureLength(string signature, bool resolve)
    {
        // [GoodCode][NUL-07] cleaned 에 서명을 다듬은 값을 대입
        string? cleaned = signature.Trim();
        if (!resolve)
        {
            return 0;
        }
        return cleaned.Length + signature.Length;
    }

    /// <summary>별칭을 쓰도록 했으면 별칭 길이를, 아니면 로그인 ID 길이를 돌려준다.</summary>
    public int ShownNameLength(string loginId, string? alias, bool useAlias)
    {
        // [GoodCode][NUL-08] shown 의 기본값을 로그인 ID 로 지정
        string? shown = loginId;
        if (useAlias)
        {
            shown = alias;
        }
        return shown?.Length ?? 0;
    }

    public int ShownTitleLength(string title, string? subtitle, bool useSubtitle)
    {
        // [GoodCode][NUL-08] shown 의 기본값을 제목으로 지정
        string? shown = title;
        if (useSubtitle)
        {
            shown = subtitle;
        }
        return shown?.Length ?? 0;
    }

    public int ShownTagLength(string tag, string? alias, bool useAlias)
    {
        // [GoodCode][NUL-08] shown 의 기본값을 태그로 지정
        string? shown = tag;
        if (useAlias)
        {
            shown = alias;
        }
        return shown?.Length ?? 0;
    }
}
