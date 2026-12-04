using Board.Api.Data;
using Board.Api.Domain;
using Microsoft.Data.Sqlite;

namespace Board.Api.Repositories;

/// <summary>audit_events 테이블.</summary>
public sealed class AuditRepository
{
    private const string Columns = "id, actor_id, action, target, client_ip, occurred_at";

    private readonly DbExecutor _db;

    public AuditRepository(DbExecutor db)
    {
        _db = db;
    }

    public long Insert(AuditEvent auditEvent)
    {
        return _db.Insert(
            "INSERT INTO audit_events (actor_id, action, target, client_ip, occurred_at) VALUES ($actor, $action, $target, $ip, $at)",
            p =>
            {
                p.AddWithValue("$actor", DbValues.OrNull(auditEvent.ActorId));
                p.AddWithValue("$action", auditEvent.Action);
                p.AddWithValue("$target", DbValues.OrNull(auditEvent.Target));
                p.AddWithValue("$ip", DbValues.OrNull(auditEvent.ClientIp));
                p.AddWithValue("$at", DbValues.ToDb(auditEvent.OccurredAt));
            });
    }

    public List<AuditEvent> FindRecent(int limit)
    {
        return _db.Query(
            "SELECT " + Columns + " FROM audit_events ORDER BY id DESC LIMIT $limit",
            p => p.AddWithValue("$limit", limit),
            Map);
    }

    public List<AuditEvent> FindOlderThan(DateTime cutoff)
    {
        return _db.Query(
            "SELECT " + Columns + " FROM audit_events WHERE occurred_at < $cutoff ORDER BY id",
            p => p.AddWithValue("$cutoff", DbValues.ToDb(cutoff)),
            Map);
    }

    public int DeleteOlderThan(DateTime cutoff)
    {
        return _db.Execute(
            "DELETE FROM audit_events WHERE occurred_at < $cutoff",
            p => p.AddWithValue("$cutoff", DbValues.ToDb(cutoff)));
    }

    private static AuditEvent Map(SqliteDataReader reader)
    {
        return new AuditEvent
        {
            Id = reader.Long("id"),
            ActorId = reader.NullableLong("actor_id"),
            Action = reader.Str("action"),
            Target = reader.NullableStr("target"),
            ClientIp = reader.NullableStr("client_ip"),
            OccurredAt = reader.Date("occurred_at"),
        };
    }
}
