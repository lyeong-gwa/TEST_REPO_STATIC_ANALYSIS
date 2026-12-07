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
        // [GoodCode][API-06] 메모리 회수는 런타임에 맡김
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
        // [GoodCode][API-06] 메모리 회수는 런타임에 맡김
        return removed;
    }
}
