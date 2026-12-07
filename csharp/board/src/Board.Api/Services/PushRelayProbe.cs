using System.Collections.Concurrent;
using System.Net.Sockets;
using Microsoft.Data.Sqlite;

namespace Board.Api.Services;

/// <summary>푸시 중계 점검: 게이트웨이 접속 확인, 큐 중계 루프, 중계 DB 버전 조회.</summary>
public sealed class PushRelayProbe
{
    public bool CanConnect(string host, int port)
    {
        // [GoodCode][RES-04][RES-07] using 으로 소켓을 자동 해제하고 명시적으로 Close
        using (Socket socket = new Socket(AddressFamily.InterNetwork, SocketType.Stream, ProtocolType.Tcp))
        {
            try
            {
                socket.Connect(host, port);
                return true;
            }
            catch (SocketException)
            {
                return false;
            }
            finally
            {
                socket.Close();
            }
        }
    }

    public void Relay(BlockingCollection<string> queue, List<string> relayed, CancellationToken token)
    {
        // [GoodCode][CTL-19] 큐가 닫히거나 취소될 때 끝나는 foreach
        foreach (string message in queue.GetConsumingEnumerable(token))
        {
            relayed.Add(message);
        }
    }

    public long SchemaVersion(string dbPath)
    {
        // [GoodCode][RES-01] using 블록과 명시적 Close 로 연결을 해제
        using (var connection = new SqliteConnection("Data Source=" + dbPath))
        {
            connection.Open();
            long version;
            using (SqliteCommand command = connection.CreateCommand())
            {
                command.CommandText = "PRAGMA user_version";
                version = (long)(command.ExecuteScalar() ?? 0L);
            }
            connection.Close();
            return version;
        }
    }
}
