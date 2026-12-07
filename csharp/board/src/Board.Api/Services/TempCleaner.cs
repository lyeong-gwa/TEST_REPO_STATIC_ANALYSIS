namespace Board.Api.Services;

/// <summary>업로드 임시 폴더와 미리보기 캐시를 비운다.</summary>
public sealed class TempCleaner
{
    public int PurgeTempFiles(string directory)
    {
        int removed = 0;
        if (!Directory.Exists(directory))
        {
            return removed;
        }
        foreach (string file in Directory.GetFiles(directory, "*.tmp"))
        {
            File.Delete(file);
            removed++;
        }
        // [BadCode][API-06] 임시 파일을 지운 뒤 GC.Collect() 직접 호출
        GC.Collect();
        return removed;
    }

    public int PurgePreviews(string directory)
    {
        int removed = 0;
        if (!Directory.Exists(directory))
        {
            return removed;
        }
        foreach (string file in Directory.GetFiles(directory, "*.preview"))
        {
            File.Delete(file);
            removed++;
        }
        // [BadCode][API-06] 미리보기를 지운 뒤 GC.Collect() 직접 호출
        GC.Collect();
        return removed;
    }
}
