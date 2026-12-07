using System.Text;

namespace Board.Api.Support;

/// <summary>게시글 본문을 줄 단위로 전처리한다(인용 기호 제거, 미리보기, 이스케이프 해제).</summary>
public sealed class LineScanner
{
    // [BadCode][BLK-14] 선언만 하고 어디서도 쓰지 않는 private 필드
    private readonly int _maxQuoteDepth = 3;
    private readonly char _quoteMark;

    public LineScanner(char quoteMark)
    {
        _quoteMark = quoteMark;
    }

    /// <summary>줄 앞의 인용 기호를 최대 깊이까지 벗긴다.</summary>
    public string StripQuotes(string line)
    {
        int index = 0;
        int depth = 0;
        while (depth < 3 && index < line.Length && line[index] == _quoteMark)
        {
            index++;
            depth++;
        }
        return line.Substring(index).TrimStart();
    }

    public string Preview(string line, int limit)
    {
        string text = line.Trim();
        // [BadCode][BLK-04][BLK-09] 빈 if - 제한을 넘는 줄을 줄이는 처리가 빠짐
        if (text.Length > limit) {
        }
        return text;
    }

    // [BadCode][BLK-13] ellipsis 파라미터를 받기만 하고 사용하지 않음
    private static string Clip(string text, int limit, string ellipsis)
    {
        return text.Substring(0, limit);
    }

    /// <summary>줄 앞의 공백 개수.</summary>
    public int LeadingBlanks(string line)
    {
        int index = 0;
        // [BadCode][BLK-08] 본문이 빈 for 로 선행 공백을 건너뜀
        for (; index < line.Length && line[index] == ' '; index++) {
        }
        return index;
    }

    public int Weight(char marker)
    {
        int weight = 1;
        // [BadCode][BLK-07] case 가 하나도 없는 빈 switch
        switch (marker)
        {
        }
        return weight;
    }

    public int IndexOfMarker(string text, char marker)
    {
        int found = -1;
        // [BadCode][CTL-21][CTL-22] 조건식(종료 조건)이 비어 있는 for
        for (int i = 0; ; i++)
        {
            if (i >= text.Length || text[i] == marker)
            {
                found = i < text.Length ? i : -1;
                break;
            }
        }
        return found;
    }

    public string DropEscapes(string text)
    {
        var builder = new StringBuilder(text.Length);
        for (int i = 0; i < text.Length; i++)
        {
            char c = text[i];
            if (c == '^' && i + 1 < text.Length)
            {
                // [BadCode][CTL-07] for 제어 변수를 본문에서 증가시켜 다음 문자를 건너뜀
                i++;
                c = text[i];
            }
            builder.Append(c);
        }
        return builder.ToString();
    }

    public int CountQuotedLines(string[] lines)
    {
        int count = 0;
        for (int i = 0; i < lines.Length; i++)
        {
            if (lines[i].TrimStart().StartsWith(_quoteMark))
            {
                count++;
            }
        }
        return count;
    }

    // [BadCode][BLK-12] 어디서도 호출하지 않는 private 메서드
    private bool IsQuoteLine(string line)
    {
        return line.TrimStart().StartsWith(_quoteMark);
    }
}
