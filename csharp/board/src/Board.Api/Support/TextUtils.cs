using System.Text;

namespace Board.Api.Support;

/// <summary>문자열 처리 유틸리티.</summary>
public static class TextUtils
{
    private const int MaxTags = 10;

    public static string Truncate(string text, int maxLength)
    {
        if (text.Length <= maxLength)
        {
            return text;
        }
        return text.Substring(0, maxLength) + "...";
    }

    /// <summary>앞뒤 공백을 없애고 연속 공백을 하나로 줄인다.</summary>
    public static string NormalizeWhitespace(string text)
    {
        int length = text.Length;
        int index = 0;
        // [GoodCode][BLK-08] 반복 본문에서 위치를 이동
        while (index < length && text[index] == ' ')
        {
            index++;
        }
        var builder = new StringBuilder(length);
        bool pendingSpace = false;
        while (index < length)
        {
            char c = text[index];
            if (char.IsWhiteSpace(c))
            {
                pendingSpace = true;
            }
            else
            {
                if (pendingSpace && builder.Length > 0)
                {
                    builder.Append(' ');
                }
                builder.Append(c);
                pendingSpace = false;
            }
            index++;
        }
        return builder.ToString();
    }

    /// <summary>"a, B ,a,c" 형태의 태그 문자열을 소문자, 중복 제거, 최대 10개로 정리한다.</summary>
    public static List<string> SplitTags(string? raw)
    {
        var tags = new List<string>();
        if (string.IsNullOrEmpty(raw))
        {
            return tags;
        }
        int start = 0;
        bool more = true;
        // [GoodCode][CTL-21][CTL-22] 종료 조건을 명시한 while 로 대체
        while (more)
        {
            int comma = raw.IndexOf(',', start);
            int end = comma < 0 ? raw.Length : comma;
            AddTag(tags, raw.Substring(start, end - start));
            more = comma >= 0;
            start = comma + 1;
        }
        return tags;
    }

    /// <summary>검색어의 백슬래시 이스케이프(\, \" ...)를 푼다.</summary>
    public static string Unescape(string text)
    {
        int length = text.Length;
        var builder = new StringBuilder(length);
        int i = 0;
        while (i < length)
        {
            char c = text[i];
            if (c == '\\' && i + 1 < length)
            {
                // [GoodCode][CTL-07] for 대신 while 을 쓰고 위치 변수는 한 곳에서 관리
                c = text[i + 1];
                i++;
            }
            builder.Append(c);
            i++;
        }
        return builder.ToString();
    }

    /// <summary>고정폭 출력(CSV 미리보기 등)용 표시 폭. 한글 음절은 2칸으로 센다.</summary>
    public static int DisplayWidth(string text)
    {
        int width = 0;
        foreach (char c in text)
        {
            width += c >= '\uAC00' && c <= '\uD7A3' ? 2 : 1;
        }
        return width;
    }

    private static void AddTag(List<string> tags, string candidate)
    {
        string tag = candidate.Trim().ToLowerInvariant();
        if (tag.Length > 0 && tags.Count < MaxTags && !tags.Contains(tag))
        {
            tags.Add(tag);
        }
    }

    // [BadCode][BLK-12] 어디서도 호출하지 않는 private 메서드
    private static bool IsHangulSyllable(char c)
    {
        return c >= '\uAC00' && c <= '\uD7A3';
    }
}
