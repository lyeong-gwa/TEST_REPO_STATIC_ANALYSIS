namespace Board.Api.Services;

/// <summary>외부 시스템에서 받은 회원 CSV 한 줄을 읽어 들이는 가져오기 작업.</summary>
public sealed class MemberImportJob
{
    public int ParseCount(string text)
    {
        try
        {
            return int.Parse(text);
        }
        // [BadCode][EXC-14] 모든 예외를 잡는 일반 catch
        catch (Exception)
        {
            return 0;
        }
    }

    public long ParseSize(string text)
    {
        try
        {
            return long.Parse(text);
        }
        // [BadCode][EXC-14] 모든 예외를 잡는 일반 catch
        catch (Exception ex)
        {
            return ex.Message.Length > 0 ? -1 : -2;
        }
    }

    public DateTime ParseJoined(string text)
    {
        try
        {
            return DateTime.Parse(text, System.Globalization.CultureInfo.InvariantCulture);
        }
        // [BadCode][EXC-14] 예외 형식을 지정하지 않은 catch
        catch
        {
            return DateTime.MinValue;
        }
    }

    public string ReadHeader(string path)
    {
        try
        {
            return File.ReadLines(path).First();
        }
        // [BadCode][EXC-05] 아무 처리도 없는 빈 catch 블록
        catch (IOException)
        {
        }
        return "";
    }

    public int ParseAge(string text)
    {
        int age = 0;
        try
        {
            age = int.Parse(text);
        }
        // [BadCode][EXC-05] 아무 처리도 없는 빈 catch 블록
        catch (FormatException)
        {
        }
        return age;
    }

    public bool TryRemove(string path)
    {
        try
        {
            File.Delete(path);
            return true;
        }
        // [BadCode][EXC-05] 아무 처리도 없는 빈 catch 블록
        catch (UnauthorizedAccessException)
        {
        }
        return false;
    }
}
