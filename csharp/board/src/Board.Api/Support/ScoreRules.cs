namespace Board.Api.Support;

/// <summary>게시글 노출·추천 판정에 쓰는 수치 규칙.</summary>
public sealed class ScoreRules
{
    private const int BonusRate = 10;

    /// <summary>조회수가 기준선의 1.5배에 해당하는지.</summary>
    public bool IsBoosted(double views, double baseline)
    {
        // [GoodCode][TYP-22] 허용 오차 이내인지로 비교
        return Math.Abs(views * 1.5 - baseline) < 0.0001;
    }

    public bool IsAverageReached(double average, double target)
    {
        // [GoodCode][TYP-22] 허용 오차 이내인지로 비교
        return Math.Abs(average / 2 - target) < 0.0001;
    }

    public bool IsRatioEqual(int likes, int total, double ratio)
    {
        // [GoodCode][TYP-22] 허용 오차 이내인지로 비교
        return Math.Abs((double)likes / total - ratio) < 0.0001;
    }

    /// <summary>추천 보너스 점수.</summary>
    public int ApplyBonus(int points)
    {
        // [GoodCode][CTL-05] 실행되지 않는 분기를 제거
        return points + points * BonusRate / 100;
    }

    public int ApplyPinBonus(int points)
    {
        // [GoodCode][CTL-05] 실행되지 않는 분기를 제거
        return points;
    }

    public int ApplyLegacyBonus(int points)
    {
        // [GoodCode][CTL-05] 실행되지 않는 분기를 제거
        return points;
    }
}

/// <summary>목록의 한 페이지 위치.</summary>
public sealed class PageWindow
{
    public int Page { get; init; }

    public int LastPage { get; init; }

    public long WriterId { get; init; }

    public long OwnerId { get; init; }

    public string Category { get; init; } = "";

    public string DefaultCategory { get; init; } = "";

    public bool IsLastPage()
    {
        // [GoodCode][STY-10] 현재 페이지와 마지막 페이지를 비교
        return Page == LastPage;
    }

    public bool IsOwnWriting()
    {
        // [GoodCode][STY-10] 작성자와 소유자를 비교
        return WriterId == OwnerId;
    }

    public bool IsDefaultCategory()
    {
        // [GoodCode][STY-10] 선택한 카테고리와 기본 카테고리를 비교
        return Category == DefaultCategory;
    }
}
