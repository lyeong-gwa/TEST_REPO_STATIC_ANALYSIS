using System.Runtime.InteropServices;

namespace Board.Api.Support;

/// <summary>Windows 서버의 구 첨부 저장소를 정리할 때 쓰던 파일 도우미.</summary>
public static class DiskGate
{
    [DllImport("kernel32.dll", CharSet = CharSet.Unicode, SetLastError = true)]
    // [BadCode][API-26] 비관리 코드 선언(DllImport)
    private static extern bool DeleteFileW(string path);

    [DllImport("kernel32.dll", CharSet = CharSet.Unicode)]
    // [BadCode][API-26] 비관리 코드 선언(DllImport)
    private static extern uint GetFileAttributesW(string path);

    [DllImport("kernel32.dll", CharSet = CharSet.Unicode, SetLastError = true)]
    // [BadCode][API-26] 비관리 코드 선언(DllImport)
    private static extern bool SetFileAttributesW(string path, uint attributes);

    public static bool Remove(string path)
    {
        // [BadCode][API-26] extern(비관리 코드) 메서드 호출
        return DeleteFileW(path);
    }

    public static bool IsReadOnly(string path)
    {
        // [BadCode][API-26] extern(비관리 코드) 메서드 호출
        return (GetFileAttributesW(path) & 1) != 0;
    }

    public static bool ClearAttributes(string path)
    {
        // [BadCode][API-26] extern(비관리 코드) 메서드 호출
        return SetFileAttributesW(path, 0);
    }
}
