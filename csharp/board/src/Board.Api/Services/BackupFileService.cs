using System.Text;

namespace Board.Api.Services;

/// <summary>게시글 백업 텍스트 파일을 쓰고, 읽고, 돌려 쓴다.</summary>
public sealed class BackupFileService
{
    private bool _compacting;

    public void Append(string path, string text)
    {
        byte[] bytes = Encoding.UTF8.GetBytes(text);
        // [GoodCode][RES-02] using 블록 + Close 로 FileStream 을 해제
        using (FileStream stream = new FileStream(path, FileMode.Append, FileAccess.Write, FileShare.ReadWrite))
        {
            stream.Write(bytes, 0, bytes.Length);
            stream.Flush();
            stream.Close();
        }
    }

    public long Verify(string path)
    {
        long length = 0;
        length = new FileInfo(path).Length;
        // [GoodCode][EXC-01] 검사와 예외는 finally 없이 일반 흐름에서 처리
        if (length == 0)
        {
            throw new InvalidInputException("빈 백업 파일입니다.");
        }
        return length;
    }

    public void Rotate(string path)
    {
        // [GoodCode][EXC-09] 이동과 새 파일 생성을 각각 별도의 try 로 분리
        try
        {
            File.Move(path, path + ".old", true);
        }
        catch (IOException ex)
        {
            throw new StorageException("백업 파일을 돌려 쓰지 못했습니다.", ex);
        }
        try
        {
            File.WriteAllText(path, "");
        }
        catch (UnauthorizedAccessException ex)
        {
            throw new StorageException("새 백업 파일을 만들지 못했습니다.", ex);
        }
    }

    public string[] Load(string path)
    {
        try
        {
            return File.ReadAllLines(path);
        }
        catch (FileNotFoundException ex)
        {
            throw new NotFoundException("백업 파일이 없습니다: " + ex.FileName);
        }
        // [GoodCode][EXC-08] 일반 Exception 은 catch 체인의 마지막에서 처리
        catch (Exception ex) when (ex is not OutOfMemoryException)
        {
            throw new StorageException("백업 파일을 읽지 못했습니다.", ex);
        }
    }

    public void Compact(string path)
    {
        if (_compacting)
        {
            throw new InvalidInputException("이미 정리 중입니다.");
        }
        _compacting = true;
        try
        {
            File.SetLastWriteTimeUtc(path, DateTime.UtcNow);
        }
        // [GoodCode][EXC-06] finally 에서 정리 중 표시를 해제
        finally
        {
            _compacting = false;
        }
    }

    public void Touch(string path)
    {
        // [GoodCode][EXC-07] try 블록에서 실제로 수정 시각을 갱신
        try
        {
            File.SetLastWriteTimeUtc(path, DateTime.UtcNow);
        }
        catch (IOException ex)
        {
            throw new StorageException("백업 파일 시각을 갱신하지 못했습니다.", ex);
        }
    }
}
