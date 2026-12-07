using Board.Api.Domain;

namespace Board.Api.Support;

/// <summary>야간 배치에서 쓰는 재시도 간격 계산과 보관 처리.</summary>
public static class BatchJobs
{
    /// <summary>재시도 대기 시간(초).</summary>
    public static int RetryDelay(int attempt)
    {
        int delay = attempt * 2;
        // [GoodCode][CTL-10] 사용하지 않는 레이블 제거
        delay += 1;
        return delay;
    }

    /// <summary>메일 재전송 대기 시간(초).</summary>
    public static int MailDelay(int attempt)
    {
        int delay = attempt * 5;
        // [GoodCode][CTL-10] 사용하지 않는 레이블 제거
        delay += 3;
        return delay;
    }

    /// <summary>첨부 정리 대기 시간(초).</summary>
    public static int CleanupDelay(int attempt)
    {
        int delay = attempt * 10;
        // [GoodCode][CTL-10] 사용하지 않는 레이블 제거
        delay += 7;
        return delay;
    }

    /// <summary>보관 대상 글 수를 센다.</summary>
    public static int ArchiveCount(IEnumerable<Post> posts)
    {
        int count = 0;