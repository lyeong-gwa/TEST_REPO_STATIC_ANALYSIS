using System.Globalization;
using System.Text;
using Board.Api.Config;
using Board.Api.Domain;
using Board.Api.Repositories;
using Board.Api.Support;
using Microsoft.Data.Sqlite;
using Microsoft.Extensions.Options;

namespace Board.Api.Services;

/// <summary>감사 로그 기록, 조회, 보관(CSV 아카이브).</summary>
public sealed class AuditService
{
    private const int MaxTargetLength = 100;

    private readonly AuditRepository _repository;
    private readonly BoardOptions _options;
    private readonly TimeProvider _time;
    private readonly ILogger<AuditService> _logger;

    public AuditService(AuditRepository repository, IOptions<BoardOptions> options, TimeProvider time, ILogger<AuditService> logger)
    {
        _repository = repository;
        _options = options.Value;
        _time = time;
        _logger = logger;
    }

    public void Record(long? actorId, string action, string? target, string? clientIp)
    {
        var auditEvent = new AuditEvent
        {
            ActorId = actorId,
            Action = action,
            Target = target == null ? null : TextUtils.Truncate(target, MaxTargetLength),
            ClientIp = clientIp,
            OccurredAt = _time.GetUtcNow().UtcDateTime,
        };
        bool written = false;
        try
        {
            _repository.Insert(auditEvent);
            written = true;
        }
        catch (SqliteException ex)
        {
            _logger.LogError(ex, "감사 로그 저장 실패: {Action}", action);
        }
        // [GoodCode][EXC-01] 실패 판정과 예외는 finally 밖에서 처리
        if (!written && _options.StrictAudit)
        {
            throw new InvalidOperationException("감사 로그를 기록하지 못했습니다.");
        }
    }

    public List<AuditEvent> Recent(int limit)
    {
        return _repository.FindRecent(Math.Clamp(limit, 1, 200));
    }

    /// <summary>cutoff 이전 이벤트를 CSV 파일 끝에 덧붙이고 DB 에서 지운다. 지운 건수를 돌려준다.</summary>
    public int Archive(DateTime cutoff, string filePath)
    {
        List<AuditEvent> events = _repository.FindOlderThan(cutoff);
        if (events.Count == 0)
        {
            return 0;
        }
        string content;
        using (var buffer = new StringWriter(CultureInfo.InvariantCulture))
        {
            var csv = new CsvWriter(buffer);
            foreach (AuditEvent auditEvent in events)
            {
                csv.WriteRow(new[]
                {
                    auditEvent.Id.ToString(CultureInfo.InvariantCulture),
                    auditEvent.ActorId?.ToString(CultureInfo.InvariantCulture),
                    auditEvent.Action,
                    auditEvent.Target,
                    auditEvent.ClientIp,
                    auditEvent.OccurredAt.ToString("O", CultureInfo.InvariantCulture),
                });
            }
            content = buffer.ToString();
        }
        byte[] bytes = Encoding.UTF8.GetBytes(content);
        // [GoodCode][RES-02][RES-07] using 블록 + Close 로 FileStream 을 해제
        using (FileStream stream = new FileStream(filePath, FileMode.Append, FileAccess.Write))
        {
            try
            {
                stream.Write(bytes, 0, bytes.Length);
                stream.Flush();
            }
            // [GoodCode][EXC-06] finally 에서 스트림을 닫음
            finally
            {
                stream.Close();
            }
        }
        _logger.LogInformation("감사 로그 {Count}건을 {File} 로 보관", events.Count, filePath);
        return _repository.DeleteOlderThan(cutoff);
    }
}
