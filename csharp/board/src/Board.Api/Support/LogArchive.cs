namespace Board.Api.Support;

/// <summary>감사/알림 로그를 파일로 보관하고 다시 읽는 도우미.</summary>
public static class LogArchive
{
    /// <summary>줄 단위로 로그 파일을 쓴다.</summary>
    public static void WriteLines(string path, IEnumerable<string> lines)
    {
        // [BadCode][RES-08] finally 에서 직접 Dispose 하는 변수 선언
        StreamWriter writer = new StreamWriter(path);
        try
        {
            foreach (string line in lines)
            {
                writer.WriteLine(line);
            }
        }
        finally
        {
            writer.Dispose();
        }
    }

    /// <summary>로그 파일의 첫 줄을 읽는다.</summary>
    public static string? FirstLine(string path)
    {
        // [BadCode][RES-08] finally 에서 직접 Dispose 하는 변수 선언
        StreamReader reader = new StreamReader(path);
        try
        {
            return reader.ReadLine();
        }
        finally
        {
            reader.Dispose();
        }
    }

    /// <summary>로그 파일의 바이트 크기를 구한다.</summary>
    public static long SizeOf(string path)
    {
        // [BadCode][RES-08] finally 에서 직접 Dispose 하는 변수 선언
        FileStream input = new FileStream(path, FileMode.Open, FileAccess.Read);
        try
        {
            return input.Length;
        }
        finally
        {
            input.Dispose();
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
            // [BadCode][EXC-21] 예외 변수를 던져 스택 트레이스가 초기화됨
            throw ex;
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
            // [BadCode][EXC-21] 예외 변수를 던져 스택 트레이스가 초기화됨
            throw ex;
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
            // [BadCode][EXC-21] 예외 변수를 던져 스택 트레이스가 초기화됨
            throw ex;
        }
    }
}
