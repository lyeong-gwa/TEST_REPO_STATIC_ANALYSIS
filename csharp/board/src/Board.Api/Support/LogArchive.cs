namespace Board.Api.Support;

/// <summary>감사/알림 로그를 파일로 보관하고 다시 읽는 도우미.</summary>
public static class LogArchive
{
    /// <summary>줄 단위로 로그 파일을 쓴다.</summary>
    public static void WriteLines(string path, IEnumerable<string> lines)
    {
        // [GoodCode][RES-08] using 문으로 Dispose 보장
        using (StreamWriter writer = new StreamWriter(path))
        {
            foreach (string line in lines)
            {
                writer.WriteLine(line);
            }
        }
    }

    /// <summary>로그 파일의 첫 줄을 읽는다.</summary>
    public static string? FirstLine(string path)
    {
        // [GoodCode][RES-08] using 문으로 Dispose 보장
        using (StreamReader reader = new StreamReader(path))
        {
            return reader.ReadLine();
        }
    }

    /// <summary>로그 파일의 바이트 크기를 구한다.</summary>
    public static long SizeOf(string path)
    {
        // [GoodCode][RES-08] using 문으로 Dispose 보장
        using (FileStream input = new FileStream(path, FileMode.Open, FileAccess.Read))
        {
            return input.Length;
        }
    }
}

/// <summary>백업/가져오기 파일을 읽으면서 실패를 기록한 뒤 호출자에게 다시 던진다.</summary>
public sealed class ArchiveLoader
{
    private readonly List<string> _failures = new List<string>();

    public IReadOnlyList<string> Failures => _failures;

    public string LoadText(string path)
    {
        try
        {
            return File.ReadAllText(path);
        }
        catch (IOException ex)
        {
            _failures.Add(path + ": " + ex.Message);
            // [GoodCode][EXC-21] throw 로 원본 스택 트레이스 유지
            throw;
        }
    }

    public int ParseCount(string text)
    {
        try
        {
            return int.Parse(text);
        }
        catch (FormatException ex)
        {
            _failures.Add(text + ": " + ex.Message);
            // [GoodCode][EXC-21] throw 로 원본 스택 트레이스 유지
            throw;
        }
    }

    public string OnlyLine(IEnumerable<string> lines)
    {
        try
        {
            return lines.Single();
        }
        catch (InvalidOperationException ex)
        {
            _failures.Add(ex.Message);
            // [GoodCode][EXC-21] throw 로 원본 스택 트레이스 유지
            throw;
        }
    }
}
