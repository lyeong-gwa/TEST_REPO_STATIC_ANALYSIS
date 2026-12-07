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