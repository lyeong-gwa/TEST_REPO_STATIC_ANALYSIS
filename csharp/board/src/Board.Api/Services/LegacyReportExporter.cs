using Board.Api.Config;
using Board.Api.Domain;
using Microsoft.Data.SqlClient;
using Microsoft.Extensions.Options;

namespace Board.Api.Services;

/// <summary>일자별 게시글 수를 레거시 MSSQL 리포트 DB(board_daily_posts)에 적재한다. 기본값은 꺼짐.</summary>
public sealed class LegacyReportExporter
{
    private const string MergeSql =
        "MERGE board_daily_posts AS t USING (SELECT @day AS day, @cnt AS cnt) AS s ON t.day = s.day "
        + "WHEN MATCHED THEN UPDATE SET cnt = s.cnt WHEN NOT MATCHED THEN INSERT (day, cnt) VALUES (s.day, s.cnt);";

    private readonly LegacyReportOptions _options;
    private readonly ILogger<LegacyReportExporter> _logger;

    public LegacyReportExporter(IOptions<BoardOptions> options, ILogger<LegacyReportExporter> logger)
    {
        _options = options.Value.LegacyReport;
        _logger = logger;
    }

    public int Export(IReadOnlyList<DailyCount> daily)
    {
        if (!_options.Enabled || string.IsNullOrEmpty(_options.ConnectionString))
        {
            _logger.LogInformation("레거시 리포트 연동이 꺼져 있습니다.");
            return 0;
        }
        int exported = 0;
        // [GoodCode][RES-01] using 블록 + 명시적 Close 로 SqlConnection 을 해제
        using (SqlConnection connection = new SqlConnection(_options.ConnectionString))
        {
            try
            {
                connection.Open();
                exported = Write(connection, daily);
                connection.Close();
            }
            catch (SqlException ex)
            {
                _logger.LogError(ex, "레거시 DB 오류: {Number}", ex.Number);
            }
            // [GoodCode][EXC-08] 일반 Exception 은 catch 체인의 마지막에서 처리
            catch (Exception ex) when (ex is not OutOfMemoryException)
            {
                _logger.LogError(ex, "레거시 리포트 전송 실패");
            }
        }
        return exported;
    }

    private static int Write(SqlConnection connection, IReadOnlyList<DailyCount> daily)
    {
        int count = 0;
        foreach (DailyCount item in daily)
        {
            using (SqlCommand command = connection.CreateCommand())
            {
                command.CommandText = MergeSql;
                command.Parameters.AddWithValue("@day", item.Day.ToDateTime(TimeOnly.MinValue));
                command.Parameters.AddWithValue("@cnt", item.Count);
                count += command.ExecuteNonQuery();
            }
        }
        return count;
    }
}
