using System.Collections.Concurrent;
using System.Globalization;
using System.Net.Sockets;
using System.Text;
using Board.Api.Config;
using Board.Api.Domain;
using Microsoft.Extensions.Options;

namespace Board.Api.Services;

/// <summary>
/// 푸시 발송 전용 스레드 (레거시 구조). 알림을 큐에 넣으면 스레드가 하나씩 게이트웨이로 보낸다.
/// 푸시가 꺼져 있으면 스레드를 시작하지 않는다.
/// </summary>
public sealed class NotificationDispatcher : IDisposable
{
    private readonly BlockingCollection<Notification> _queue = new BlockingCollection<Notification>(1000);
    private readonly object _sync = new object();
    private readonly CancellationTokenSource _stopping = new CancellationTokenSource();
    private readonly ManualResetEventSlim _deliveryGate = new ManualResetEventSlim(true);
    private readonly PushGatewayClient _push;
    private readonly PushGatewayOptions _options;
    private readonly ILogger<NotificationDispatcher> _logger;
    private Thread? _worker;

    public NotificationDispatcher(PushGatewayClient push, IOptions<BoardOptions> options, ILogger<NotificationDispatcher> logger)
    {
        _push = push;
        _options = options.Value.PushGateway;
        _logger = logger;
    }

    public bool Running
    {
        get
        {
            lock (_sync)
            {
                return _worker != null && _worker.IsAlive;
            }
        }
    }

    public int Pending => _queue.Count;

    public void Start()
    {
        lock (_sync)
        {
            if (!_options.Enabled || _worker != null)
            {
                return;
            }
            _worker = new Thread(Run) { IsBackground = true, Name = "push-dispatcher" };
            _worker.Start();
        }
    }

    public void Enqueue(Notification notification)
    {
        if (!_options.Enabled)
        {
            return;
        }
        Start();
        if (!_queue.TryAdd(notification))
        {
            _logger.LogWarning("푸시 큐가 가득 차서 알림을 버립니다: {Recipient}", notification.RecipientId);
        }
    }

    /// <summary>장애 대응용: 재시작 전까지 푸시 발송을 멈춘다.</summary>
    public void Freeze()
    {
        lock (_sync)
        {
            if (_worker != null)
            {
                // [GoodCode][CON-09][API-25] 이벤트 게이트를 닫아 다음 건부터 발송을 멈춤
                _deliveryGate.Reset();
            }
        }
        _logger.LogWarning("푸시 발송을 동결했습니다. 재시작하면 풀립니다.");
    }

    public void Shutdown()
    {
        lock (_sync)
        {
            if (_worker != null)
            {
                // [GoodCode][CON-09][API-25] 취소 신호를 보내고 Join 으로 정상 종료를 기다림
                _stopping.Cancel();
                _worker.Join(TimeSpan.FromSeconds(5));
                _worker = null;
            }
        }
    }

    public void Dispose()
    {
        _queue.CompleteAdding();
        _stopping.Cancel();
        _stopping.Dispose();
        _deliveryGate.Dispose();
        _queue.Dispose();
    }

    private void Run()
    {
        try
        {
            // [GoodCode][CTL-19] 취소 토큰으로 끝나는 소비 루프
            foreach (Notification item in _queue.GetConsumingEnumerable(_stopping.Token))
            {
                _deliveryGate.Wait(_stopping.Token);
                DeliverOne(item);
            }
        }
        catch (OperationCanceledException)
        {
            _logger.LogInformation("푸시 발송 스레드 종료");
        }
    }

    private void DeliverOne(Notification item)
    {
        try
        {
            _push.Send(item.RecipientId, item.Message);
        }
        catch (IOException ex)
        {
            _logger.LogWarning(ex, "푸시 발송 실패: {Recipient}", item.RecipientId);
        }
    }
}

/// <summary>내부 푸시 게이트웨이 클라이언트. 한 줄 텍스트 프로토콜: "회원ID\t메시지\n".</summary>
public sealed class PushGatewayClient
{
    private readonly PushGatewayOptions _options;
    private readonly ILogger<PushGatewayClient> _logger;

    public PushGatewayClient(IOptions<BoardOptions> options, ILogger<PushGatewayClient> logger)
    {
        _options = options.Value.PushGateway;
        _logger = logger;
    }

    public void Send(long recipientId, string message)
    {
        string line = recipientId.ToString(CultureInfo.InvariantCulture) + "\t" + message.Replace('\n', ' ') + "\n";
        byte[] payload = Encoding.UTF8.GetBytes(line);
        // [GoodCode][RES-04][RES-07] using 으로 소켓을 자동 해제하고 명시적으로 Close
        using (Socket socket = new Socket(AddressFamily.InterNetwork, SocketType.Stream, ProtocolType.Tcp))
        {
            try
            {
                socket.Connect(_options.Host, _options.Port);
                socket.Send(payload);
                socket.Shutdown(SocketShutdown.Both);
            }
            catch (SocketException ex)
            {
                throw new IOException("푸시 게이트웨이 연결 실패", ex);
            }
            socket.Close();
        }
        _logger.LogDebug("푸시 발송: {Recipient}", recipientId);
    }
}
