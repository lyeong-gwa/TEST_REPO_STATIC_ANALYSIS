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
        // [BadCode][CTL-20] for 조건식에서 매 반복마다 Count() 를 호출
        for (int i = 0; i < values.Count(); i++)
        {
            if (i > 0)
            {
                _writer.Write(',');
            }
            _writer.Write(Escape(values.ElementAt(i)));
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
        for (int i = 0; i < length; i++)
        {
            char c = line[i];
            if (inQuotes)
            {
                if (c == '"' && i + 1 < length && line[i + 1] == '"')
                {
                    current.Append('"');
                    // [BadCode][CTL-07] 이스케이프된 따옴표를 건너뛰려고 for 제어 변수를 증가
                    i++;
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
