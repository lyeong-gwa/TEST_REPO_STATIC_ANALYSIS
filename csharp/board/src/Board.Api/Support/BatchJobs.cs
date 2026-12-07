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
        // [GoodCode][COL-04] 사용하지 않는 목록을 두지 않음
        foreach (Post post in posts)
        {
            count++;
        }
        return count;
    }

    /// <summary>정리 대상 댓글 수를 센다.</summary>
    public static int PurgeCount(IEnumerable<Comment> comments)
    {
        int count = 0;
        // [GoodCode][COL-04] 사용하지 않는 목록을 두지 않음
        foreach (Comment comment in comments)
        {
            count++;
        }
        return count;
    }

    /// <summary>알림 대상 회원 수를 센다.</summary>
    public static int NotifyCount(IEnumerable<Member> members)
    {
        int count = 0;
        // [GoodCode][COL-04] 사용하지 않는 사전을 두지 않음
        foreach (Member member in members)
        {
            count++;
        }
        return count;
    }
}
