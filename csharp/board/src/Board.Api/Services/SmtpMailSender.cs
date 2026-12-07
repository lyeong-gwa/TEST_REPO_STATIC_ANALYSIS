using System.Net.Sockets;
using System.Text;
using Board.Api.Config;
using Board.Api.Support;
using Microsoft.Extensions.Options;

namespace Board.Api.Services;

/// <summary>내부 릴레이 SMTP 로 알림 메일을 보내는 최소 구현 (인증/TLS 없음, 레거시).</summary>
public sealed class SmtpMailSender
{
    private readonly MailOptions _options;
    private readonly ILogger<SmtpMailSender> _logger;

    public SmtpMailSender(IOptions<BoardOptions> options, ILogger<SmtpMailSender> logger)
    {
        _options = options.Value.Mail;
        _logger = logger;
    }

    public void Send(string to, string subject, string body)
    {
        if (!_options.Enabled)
        {
            return;
        }
        string[] commands =
        {
            "HELO board.local",
            "MAIL FROM:<" + _options.From + ">",
            "RCPT TO:<" + to + ">",
            "DATA",
            "Subject: " + subject + "\r\nContent-Type: text/plain; charset=utf-8\r\n\r\n" + body + "\r\n.",
        };
        // [GoodCode][RES-04][RES-07] using 으로 소켓을 자동 해제하고 명시적으로 Close
        using (Socket socket = new Socket(AddressFamily.InterNetwork, SocketType.Stream, ProtocolType.Tcp))
        {
            try
            {
                socket.Connect(_options.Host, _options.Port);
                Converse(socket, commands);
            }
            catch (SocketException ex)
            {
                throw new IOException("메일 서버 통신 실패", ex);
            }
            // [GoodCode][EXC-07] try 블록에서 QUIT 을 보내 세션을 정리
            try
            {
                socket.Send(Encoding.ASCII.GetBytes("QUIT\r\n"));
            }
            catch (SocketException ex)
            {
                _logger.LogDebug(ex, "QUIT 전송 실패");
            }
            socket.Close();
        }
        _logger.LogInformation("메일 발송: {To}", PrivacyMasker.MaskEmail(to));
    }

    private static void Converse(Socket socket, string[] commands)
    {
        var buffer = new byte[512];
        socket.Receive(buffer);
        foreach (string command in commands)
        {
            socket.Send(Encoding.UTF8.GetBytes(command + "\r\n"));
            socket.Receive(buffer);
        }
    }
}
