using System.Text;

namespace Board.Api.Services;

/// <summary>게시글 백업 텍스트 파일을 쓰고, 읽고, 돌려 쓴다.</summary>
public sealed class BackupFileService
{
    private bool _compacting;

    public void Append(string path, string text)
    {
        byte[] bytes = Encoding.UTF8.GetBytes(text);
        // [BadCode][RES-02] FileStream 을 열고 Close 하지 않음
        FileStream stream = File.Open(path, FileMode.Append, FileAccess.Write, FileShare.ReadWrite);
        stream.Write(bytes, 0, bytes.Length);
        stream.Flush();
    }

    public long Verify(string path)
    {
        long length = 0;
        try
        {
            length = new FileInfo(path).Length;
        }
        finally
        {
            if (length == 0)
            {
                // [BadCode][EXC-01] finally 블록에서 예외를 던짐
                throw new InvalidInputException("빈 백업 파일입니다.");
            }
        }
        return length;
    }

    public void Rotate(string path)
    {
        try
        {
            File.Move(path, path + ".old", true);
            // [BadCode][EXC-09] try 블록 안에 또 다른 try 를 중첩
            try
            {
                File.WriteAllText(path, "");
            }
            catch (UnauthorizedAccessException ex)
            {
                throw new StorageException("새 백업 파일을 만들지 못했습니다.", ex);
            }
        }
        catch (IOException ex)
        {
            throw new StorageException("백업 파일을 돌려 쓰지 못했습니다.", ex);
        }
    }

    public string[] Load(string path)
    {
        try
        {
            return File.ReadAllLines(path);
        }
        // [BadCode][EXC-08] 일반 Exception 을 구체적인 FileNotFoundException 보다 먼저 처리
        catch (Exception ex) when (ex is not OutOfMemoryException)
        {
            throw new StorageException("백업 파일을 읽지 못했습니다.", ex);
        }
        catch (FileNotFoundException ex)
        {
            throw new NotFoundException("백업 파일이 없습니다: " + ex.FileName);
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
        // [BadCode][EXC-06] 아무 처리도 없는 빈 finally 블록
        finally
        {
        }
    }

    public void Touch(string path)
    {
        // [BadCode][EXC-07] 비어 있는 try 블록 - 수정 시각 갱신이 빠짐
        try
        {
        }
        catch (IOException ex)
        {
            throw new StorageException("백업 파일 시각을 갱신하지 못했습니다.", ex);
        }
    }
}
