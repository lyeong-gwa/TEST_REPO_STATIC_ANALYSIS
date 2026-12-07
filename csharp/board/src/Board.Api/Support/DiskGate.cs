using System.Runtime.InteropServices;

namespace Board.Api.Support;

/// <summary>Windows 서버의 구 첨부 저장소를 정리할 때 쓰던 파일 도우미.</summary>
public static class DiskGate
{

    public static bool Remove(string path)
    {
        // [GoodCode][API-26] 관리 코드 File.Delete 사용
        File.Delete(path);
        return !File.Exists(path);
    }

    public static bool IsReadOnly(string path)
    {
        // [GoodCode][API-26] 관리 코드 File.GetAttributes 사용
        return (File.GetAttributes(path) & FileAttributes.ReadOnly) != 0;
    }

    public static bool ClearAttributes(string path)
    {
        // [GoodCode][API-26] 관리 코드 File.SetAttributes 사용
        File.SetAttributes(path, FileAttributes.Normal);
        return true;
    }
}
