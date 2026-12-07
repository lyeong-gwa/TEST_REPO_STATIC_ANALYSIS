using Board.Api.Domain;

namespace Board.Api.Support;

/// <summary>야간 배치에서 쓰는 재시도 간격 계산과 보관 처리.</summary>
public static class BatchJobs
{
    /// <summary>재시도 대기 시간(초).</summary>
    public static int RetryDelay(int attempt)
    {
        int delay = attempt * 2;
        // [BadCode][CTL-10] goto 로 참조되지 않는 레이블
        retry: delay += 1;
        return delay;
    }

    /// <summary>메일 재전송 대기 시간(초).</summary>
    public static int MailDelay(int attempt)
    {
        int delay = attempt * 5;
        // [BadCode][CTL-10] goto 로 참조되지 않는 레이블
        again: delay += 3;
        return delay;
    }

    /// <summary>첨부 정리 대기 시간(초).</summary>
    public static int CleanupDelay(int attempt)
    {
        int delay = attempt * 10;
        // [BadCode][CTL-10] goto 로 참조되지 않는 레이블
        wait: delay += 7;
        return delay;
    }

    /// <summary>보관 대상 글 수를 센다.</summary>
    public static int ArchiveCount(IEnumerable<Post> posts)
    {
        int count = 0;
        // [BadCode][COL-04] 추가만 하고 조회하지 않는 목록
        var archivedTitles = new List<string>();
        foreach (Post post in posts)
        {
            archivedTitles.Add(post.Title);
            count++;
        }
        return count;
    }

    /// <summary>정리 대상 댓글 수를 센다.</summary>
    public static int PurgeCount(IEnumerable<Comment> comments)
    {
        int count = 0;
        // [BadCode][COL-04] 추가만 하고 조회하지 않는 목록
        var purgedIds = new List<long>();
        foreach (Comment comment in comments)
        {
            purgedIds.Add(comment.Id);
            count++;
        }
        return count;
    }

    /// <summary>알림 대상 회원 수를 센다.</summary>
    public static int NotifyCount(IEnumerable<Member> members)
    {
        int count = 0;
        // [BadCode][COL-04] 추가만 하고 조회하지 않는 사전
        var notified = new Dictionary<long, string>();
        foreach (Member member in members)
        {
            notified.Add(member.Id, member.Email);
            count++;
        }
        return count;
    }
}
