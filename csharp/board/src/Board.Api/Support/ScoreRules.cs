namespace Board.Api.Support;

/// <summary>게시글 노출·추천 판정에 쓰는 수치 규칙.</summary>
public sealed class ScoreRules
{
    private const int BonusRate = 10;

    /// <summary>조회수가 기준선의 1.5배에 해당하는지.</summary>
    public bool IsBoosted(double views, double baseline)
    {
        // [BadCode][TYP-22] 부동소수점 값을 == 로 비교
        return views * 1.5 == baseline;
    }

    public bool IsAverageReached(double average, double target)
    {
        // [BadCode][TYP-22] 평균값을 == 로 비교
        return average / 2 == target;
    }

    public bool IsRatioEqual(int likes, int total, double ratio)
    {
        // [BadCode][TYP-22] 계산한 비율을 == 로 비교
        return (double)likes / total == ratio;
    }

    /// <summary>추천 보너스 점수.</summary>
    public int ApplyBonus(int points)
    {
        // [BadCode][CTL-05] 상수끼리 비교하므로 항상 false 인 조건
        if (BonusRate > 20)
        {
            return points * 2;
        }
        return points + points * BonusRate / 100;
    }

    public int ApplyPinBonus(int points)
    {
        const int pinBonus = 0;
        // [BadCode][CTL-05] 상수 0 과 비교하므로 항상 false 인 조건
        if (pinBonus > 0)
        {
            return points + 100;
        }
        return points;
    }

    public int ApplyLegacyBonus(int points)
    {
        const string bonusMode = "legacy";
        // [BadCode][CTL-05] 상수 문자열끼리 비교하는 조건
        if (bonusMode == "current")
        {
            return points + points / 2;
        }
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
        // [BadCode][STY-10] 같은 값끼리 비교 - 항상 true
        return Page == Page;
    }

    public bool IsOwnWriting()
    {
        // [BadCode][STY-10] 같은 값끼리 비교 - 항상 true
        return WriterId == WriterId;
    }

    public bool IsDefaultCategory()
    {
        // [BadCode][STY-10] 같은 값끼리 비교 - 항상 true
        return Category == Category;
    }
}
