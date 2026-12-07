namespace Board.Api.Support;

/// <summary>QA 환경에서만 통과시키는 샘플 주민등록번호를 구분한다.</summary>
public sealed class ResidentNoGuard
{
    private readonly string _sample;

    public ResidentNoGuard(string sample)
    {
        _sample = sample;
    }

    public static ResidentNoGuard ForQa()
    {
        // [GoodCode][SEC-02] 샘플 번호를 환경 설정에서 읽음
        return new ResidentNoGuard(Environment.GetEnvironmentVariable("BOARD_QA_RESIDENT_NO") ?? "");
    }

    public bool IsSample(string? residentNo)
    {
        return _sample.Length > 0 && residentNo == _sample;
    }
}
