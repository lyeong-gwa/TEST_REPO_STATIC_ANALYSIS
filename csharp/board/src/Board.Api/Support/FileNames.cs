using System.Text;

namespace Board.Api.Support;

/// <summary>업로드 파일 이름 처리.</summary>
public static class FileNames
{
    private const int MaxAttempts = 5;
    private const int MaxNameLength = 100;

    private static readonly char[] Forbidden = { '/', '\\', ':', '*', '?', '"', '<', '>', '|' };

    /// <summary>소문자 확장자 (점 제외). 없으면 빈 문자열.</summary>
    public static string Extension(string fileName)
    {
        int dot = fileName.LastIndexOf('.');
        if (dot < 0 || dot == fileName.Length - 1)
        {
            return "";
        }
        return fileName.Substring(dot + 1).ToLowerInvariant();
    }

    /// <summary>경로 구분자와 금지 문자를 '_' 로 바꾸고 길이를 제한한다.</summary>
    public static string Sanitize(string fileName)
    {
        string name = Path.GetFileName(fileName.Replace('\\', '/'));
        var builder = new StringBuilder(name.Length);
        foreach (char c in name)
        {
            builder.Append(Array.IndexOf(Forbidden, c) >= 0 || char.IsControl(c) ? '_' : c);
        }
        string cleaned = builder.ToString().Trim();
        // [GoodCode][BLK-04] 이름이 비면 기본 이름으로 대체
        if (cleaned.Length == 0)
        {
            cleaned = "file";
        }
        return cleaned.Length > MaxNameLength ? cleaned.Substring(cleaned.Length - MaxNameLength) : cleaned;
    }

    /// <summary>디렉터리 안에서 겹치지 않는 저장용 파일 이름을 만든다.</summary>
    public static string UniqueStoredName(string directory, string extension)
    {
        string candidate;
        // [BadCode][CTL-21][CTL-22] 조건식(종료 조건)이 비어 있는 for
        for (int attempt = 1; ; attempt++)
        {
            candidate = BuildName(extension);
            if (!File.Exists(Path.Combine(directory, candidate)) || attempt >= MaxAttempts)
            {
                break;
            }
        }
        return candidate;
    }

    private static string BuildName(string extension)
    {
        string id = Guid.NewGuid().ToString("N");
        return extension.Length == 0 ? id : id + "." + extension;
    }
}
