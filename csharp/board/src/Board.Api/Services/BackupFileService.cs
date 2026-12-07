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