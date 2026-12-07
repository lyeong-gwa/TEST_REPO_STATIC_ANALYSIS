using System.Collections.Concurrent;
using System.Net.Sockets;
using Microsoft.Data.Sqlite;

namespace Board.Api.Services;

/// <summary>푸시 중계 점검: 게이트웨이 접속 확인, 큐 중계 루프, 중계 DB 버전 조회.</summary>
public sealed class PushRelayProbe
{
    public bool CanConnect(string host, int port)
    {
        // [BadCode][RES-04][RES-07] Socket 을 만들고 닫지 않음
        Socket socket = new Socket(AddressFamily.InterNetwork, SocketType.Stream, ProtocolType.Tcp);
        try
        {
            socket.Connect(host, port);
            return true;
        }
        catch (SocketException)
        {
            return false;
        }
    }

    public void Relay(BlockingCollection<string> queue, List<string> relayed, CancellationToken token)
    {
        // [BadCode][CTL-19] break 없는 while(true) - 취소 예외로만 빠져나옴
        while (true)
        {
            relayed.Add(queue.Take(token));
        }
    }

    public long SchemaVersion(string dbPath)
    {
        // [BadCode][RES-01] 연결을 열고 Close/Dispose 없이 메서드를 빠져나감
        var connection = new SqliteConnection("Data Source=" + dbPath);
        connection.Open();
        using (SqliteCommand command = connection.CreateCommand())
        {
            command.CommandText = "PRAGMA user_version";
            return (long)(command.ExecuteScalar() ?? 0L);
        }
    }
}
