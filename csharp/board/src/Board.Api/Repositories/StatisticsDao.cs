using System.Globalization;
using Board.Api.Data;
using Board.Api.Domain;
using Microsoft.Data.Sqlite;

namespace Board.Api.Repositories;

/// <summary>
/// 통계용 레거시 DAO. 집계 쿼리를 여러 번 돌리기 때문에 DbExecutor 대신 연결을 직접 다룬다.
/// </summary>
public sealed class StatisticsDao
{
    private readonly DbExecutor _db;

    public StatisticsDao(DbExecutor db)
    {
        _db = db;
    }

    public List<DailyCount> CountPostsByDay(DateTime fromInclusive, DateTime toExclusive)
    {
        var result = new List<DailyCount>();
        using (var connection = new SqliteConnection(_db.ConnectionString))
        {
            connection.Open();
            using (SqliteCommand command = connection.CreateCommand())
            {
                command.CommandText =
                    "SELECT substr(created_at, 1, 10) AS day, COUNT(*) AS cnt FROM posts "
                    + "WHERE status <> 'D' AND created_at >= $from AND created_at < $to GROUP BY day ORDER BY day";
                command.Parameters.AddWithValue("$from", DbValues.ToDb(fromInclusive));
                command.Parameters.AddWithValue("$to", DbValues.ToDb(toExclusive));
                using (SqliteDataReader reader = command.ExecuteReader())
                {
                    while (reader.Read())
                    {
                        DateOnly day = DateOnly.ParseExact(reader.Str("day"), "yyyy-MM-dd", CultureInfo.InvariantCulture);
                        result.Add(new DailyCount(day, reader.Int("cnt")));
                    }
                }
            }
            connection.Close();
        }
        return result;
    }

    public BoardTotals Totals()
    {
        long members;
        long posts;
        long comments;
        using (var connection = new SqliteConnection(_db.ConnectionString))
        {
            connection.Open();
            members = Count(connection, "SELECT COUNT(*) FROM members WHERE active = 1");
            posts = Count(connection, "SELECT COUNT(*) FROM posts WHERE status = 'P'");
            comments = Count(connection, "SELECT COUNT(*) FROM comments WHERE deleted = 0");
            connection.Close();
        }
        return new BoardTotals(members, posts, comments);
    }

    public List<AuthorCount> TopAuthors(int limit)
    {
        var result = new List<AuthorCount>();
        // [GoodCode][RES-01] using 블록과 명시적 Close 로 연결을 해제
        using (var connection = new SqliteConnection(_db.ConnectionString))
        {
            connection.Open();
            using (SqliteCommand command = connection.CreateCommand())
            {
                command.CommandText =
                    "SELECT m.id AS author_id, m.nickname AS nickname, COUNT(p.id) AS cnt FROM members m "
                    + "JOIN posts p ON p.author_id = m.id AND p.status = 'P' GROUP BY m.id, m.nickname ORDER BY cnt DESC, m.id LIMIT $limit";
                command.Parameters.AddWithValue("$limit", limit);
                using (SqliteDataReader reader = command.ExecuteReader())
                {
                    while (reader.Read())
                    {
                        result.Add(new AuthorCount(reader.Long("author_id"), reader.Str("nickname"), reader.Int("cnt")));
                    }
                }
            }
            connection.Close();
        }
        return result;
    }

    private static long Count(SqliteConnection connection, string sql)
    {
        using (SqliteCommand command = connection.CreateCommand())
        {
            command.CommandText = sql;
            return Convert.ToInt64(command.ExecuteScalar(), CultureInfo.InvariantCulture);
        }
    }
}
