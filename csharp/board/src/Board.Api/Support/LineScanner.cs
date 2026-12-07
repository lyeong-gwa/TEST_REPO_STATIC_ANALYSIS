using System.Text;

namespace Board.Api.Support;

/// <summary>게시글 본문을 줄 단위로 전처리한다(인용 기호 제거, 미리보기, 이스케이프 해제).</summary>
public sealed class LineScanner
{
    private readonly char _quoteMark;

    public LineScanner(char quoteMark)
    {
        _quoteMark = quoteMark;
    }

    // [GoodCode][BLK-14] StripQuotes 에서 사용하는 private 필드
    private readonly int _maxQuoteDepth = 3;

    /// <summary>줄 앞의 인용 기호를 최대 깊이까지 벗긴다.</summary>
    public string StripQuotes(string line)
    {
        int index = 0;
        int depth = 0;
        while (depth < _maxQuoteDepth && index < line.Length && line[index] == _quoteMark)
        {
            index++;
            depth++;
        }
        return line.Substring(index).TrimStart();
    }

    public string Preview(string line, int limit)
    {
        string text = line.Trim();
        // [GoodCode][BLK-04][BLK-09] 제한을 넘는 줄은 잘라냄
        if (text.Length > limit) {
            text = Clip(text, limit, "...");
        }
        return text;
    }

    // [GoodCode][BLK-13] 모든 파라미터를 사용
    private static string Clip(string text, int limit, string ellipsis)
    {
        return text.Substring(0, limit) + ellipsis;
    }

    /// <summary>줄 앞의 공백 개수.</summary>
    public int LeadingBlanks(string line)
    {
        int index = 0;
        // [GoodCode][BLK-08] 반복 본문에서 위치를 이동
        while (index < line.Length && line[index] == ' ') {
            index++;
        }
        return index;
    }

    public int Weight(char marker)
    {
        int weight = 1;
        // [GoodCode][BLK-07] 표시 문자별 가중치를 case 로 명시
        switch (marker)
        {
            case '#':
                weight = 3;
                break;
            case '*':
                weight = 2;
                break;
            default:
                break;
        }
        return weight;
    }

    public int IndexOfMarker(string text, char marker)
    {
        int found = -1;
        // [GoodCode][CTL-21][CTL-22] 종료 조건을 명시한 for
        for (int i = 0; i < text.Length; i++)
        {
            if (text[i] == marker)
            {
                found = i;
                break;
            }
        }
        return found;
    }

    public string DropEscapes(string text)
    {
        var builder = new StringBuilder(text.Length);
        // [GoodCode][CTL-07] 제어 변수를 직접 관리하는 while 로 변경
        int i = 0;
        while (i < text.Length)
        {
            char c = text[i];
            if (c == '^' && i + 1 < text.Length)
            {
                i++;
                c = text[i];
            }
            builder.Append(c);
            i++;
        }
        return builder.ToString();
    }

    public int CountQuotedLines(string[] lines)
    {
        int count = 0;
        for (int i = 0; i < lines.Length; i++)
        {
            if (IsQuoteLine(lines[i]))
            {
                count++;
            }
        }
        return count;
    }

    // [GoodCode][BLK-12] CountQuotedLines 에서 호출하는 private 메서드
    private bool IsQuoteLine(string line)
    {
        return line.TrimStart().StartsWith(_quoteMark);
    }
}
