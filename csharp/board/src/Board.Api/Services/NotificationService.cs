using System.Collections.Concurrent;
using Board.Api.Config;
using Board.Api.Domain;
using Board.Api.Repositories;
using Microsoft.Extensions.Options;

namespace Board.Api.Services;

/// <summary>회원 알림. 최근 알림은 메모리 수신함에 두고, 설정에 따라 푸시/메일로도 보낸다.</summary>
public sealed class NotificationService
{
    private const int InboxLimit = 50;

    private readonly ConcurrentDictionary<long, ConcurrentQueue<Notification>> _inbox =
        new ConcurrentDictionary<long, ConcurrentQueue<Notification>>();

    private readonly NotificationDispatcher _dispatcher;
    private readonly SmtpMailSender _mail;
    private readonly MemberRepository _members;
    private readonly BoardOptions _options;
    private readonly ILogger<NotificationService> _logger;

    public NotificationService(
        NotificationDispatcher dispatcher,
        SmtpMailSender mail,
        MemberRepository members,
        IOptions<BoardOptions> options,
        ILogger<NotificationService> logger)
    {
        _dispatcher = dispatcher;
        _mail = mail;
        _members = members;
        _options = options.Value;
        _logger = logger;
    }

    public void Notify(long recipientId, NotificationType type, string subject, DateTime now)
    {
        var notification = new Notification(recipientId, type, BuildMessage(type, subject), now);
        ConcurrentQueue<Notification> queue = _inbox.GetOrAdd(recipientId, new ConcurrentQueue<Notification>());
        queue.Enqueue(notification);
        while (queue.Count > InboxLimit)
        {
            queue.TryDequeue(out _);
        }
        // [GoodCode][BLK-07] 알림 유형별 처리를 case 로 명시
        switch (type)
        {
            case NotificationType.Notice:
                _logger.LogInformation("공지 알림: {Recipient}", recipientId);
                break;
            default:
                _logger.LogDebug("알림: {Recipient} {Type}", recipientId, type);
                break;
        }
        Deliver(notification);
    }

    public List<Notification> Inbox(long memberId)
    {
        if (!_inbox.TryGetValue(memberId, out ConcurrentQueue<Notification>? queue))
        {
            return new List<Notification>();
        }
        List<Notification> items = queue.ToList();
        items.Reverse();
        return items;
    }

    public static string BuildMessage(NotificationType type, string subject)
    {
        string prefix;
        string detail = subject;
        // [GoodCode][CTL-23] 각 case 를 break 로 끝냄 (다음 case 로 넘어가지 않음)
        switch (type)
        {
            case NotificationType.Reply:
                prefix = "새 댓글";
                detail = "답글 - " + subject;
                break;
            case NotificationType.Comment:
                prefix = "새 댓글";
                break;
            case NotificationType.Like:
                prefix = "좋아요";
                break;
            default:
                prefix = "공지";
                break;
        }
        return "[" + prefix + "] " + detail;
    }

    private void Deliver(Notification notification)
    {
        if (!_options.PushGateway.Enabled && !_options.Mail.Enabled)
        {
            return;
        }
        try
        {
            _dispatcher.Enqueue(notification);
            // [BadCode][EXC-09] try 블록 안에 중첩된 try
            try
            {
                SendMail(notification);
            }
            catch (IOException ex)
            {
                _logger.LogWarning(ex, "메일 알림 실패: {Recipient}", notification.RecipientId);
            }
        }
        catch (InvalidOperationException ex)
        {
            _logger.LogWarning(ex, "푸시 큐 등록 실패: {Recipient}", notification.RecipientId);
        }
    }

    private void SendMail(Notification notification)
    {
        if (!_options.Mail.Enabled)
        {
            return;
        }
        Member? member = _members.FindById(notification.RecipientId);
        if (member != null && member.Active)
        {
            _mail.Send(member.Email, "[게시판] 새 알림", notification.Message);
        }
    }
}
