using System.Text;

namespace Board.Api.Support;

/// <summary>RFC 4180 형태의 간단한 CSV 작성/해석기.</summary>
public sealed class CsvWriter
{
    private readonly TextWriter _writer;
    private int _rows;

    public CsvWriter(TextWriter writer)
    {
        _writer = writer;
    }

    public int Rows => _rows;

    public void WriteRow(IEnumerable<string?> values)
    {
        List<string?> items = values.ToList();
        int count = items.Count;
        // [GoodCode][CTL-20] 반복 횟수를 미리 구한 변수와 비교
        for (int i = 0; i < count; i++)
        {
            if (i > 0)
            {
                _writer.Write(',');
            }
            _writer.Write(Escape(items[i]));
        }
        _writer.Write("\r\n");
        _rows++;
    }

    public static List<string> ParseLine(string line)
    {
        var fields = new List<string>();
        var current = new StringBuilder();
        bool inQuotes = false;
        int length = line.Length;
        int i = 0;
        while (i < length)
        {
            char c = line[i];
            int step = 1;
            if (inQuotes)
            {
                if (c == '"' && i + 1 < length && line[i + 1] == '"')
                {
                    current.Append('"');
                    // [GoodCode][CTL-07] while 루프에서 이동 폭을 계산해 한 곳에서만 위치를 갱신
                    step = 2;
                }
                else if (c == '"')
                {
                    inQuotes = false;
                }
                else
                {
                    current.Append(c);
                }
            }
            else if (c == '"')
            {
                inQuotes = true;
            }
            else if (c == ',')
            {
                fields.Add(current.ToString());
                current.Clear();
            }
            else
            {
                current.Append(c);
            }
            i += step;
        }
        fields.Add(current.ToString());
        return fields;
    }

    private static string Escape(string? value)
    {
        if (string.IsNullOrEmpty(value))
        {
            return "";
        }
        if (value.IndexOfAny(new[] { ',', '"', '\r', '\n' }) < 0)
        {
            return value;
        }
        return "\"" + value.Replace("\"", "\"\"") + "\"";
    }
}
