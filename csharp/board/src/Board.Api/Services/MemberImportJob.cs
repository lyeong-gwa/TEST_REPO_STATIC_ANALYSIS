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
        // [GoodCode][EXC-14] 숫자 형식 오류만 catch
        catch (FormatException)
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
        // [GoodCode][EXC-14] 숫자 형식 오류만 catch
        catch (FormatException ex)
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
        // [GoodCode][EXC-14] 날짜 형식 오류만 catch
        catch (FormatException)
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
        // [GoodCode][EXC-05] 읽지 못하면 빈 헤더를 돌려줌
        catch (IOException)
        {
            return "";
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
        // [GoodCode][EXC-05] 형식 오류를 표준 오류 출력에 남김
        catch (FormatException)
        {
            Console.Error.WriteLine("나이 형식 오류: " + text);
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
        // [GoodCode][EXC-05] 권한이 없으면 삭제 실패로 처리
        catch (UnauthorizedAccessException)
        {
            return false;
        }
        return false;
    }
}
