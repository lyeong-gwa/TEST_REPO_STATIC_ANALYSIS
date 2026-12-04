namespace Board.Api.Domain;

/// <summary>알림 유형.</summary>
public enum NotificationType
{
    Comment,
    Reply,
    Like,
    Notice,
}

/// <summary>회원에게 보내는 알림.</summary>
public sealed record Notification(long RecipientId, NotificationType Type, string Message, DateTime CreatedAt);

/// <summary>감사 로그 한 건.</summary>
public class AuditEvent
{
    public long Id { get; set; }

    public long? ActorId { get; set; }

    public string Action { get; set; } = "";

    public string? Target { get; set; }

    public string? ClientIp { get; set; }

    public DateTime OccurredAt { get; set; }
}

/// <summary>일자별 게시글 수.</summary>
public sealed record DailyCount(DateOnly Day, int Count);

/// <summary>작성자별 게시글 수.</summary>
public sealed record AuthorCount(long AuthorId, string Nickname, int Posts);

/// <summary>전체 건수.</summary>
public sealed record BoardTotals(long Members, long Posts, long Comments);

/// <summary>관리자 대시보드용 통계 스냅샷.</summary>
public sealed record StatisticsSnapshot(
    BoardTotals Totals,
    IReadOnlyList<DailyCount> Daily,
    IReadOnlyList<AuthorCount> TopAuthors,
    DateTime GeneratedAt);
