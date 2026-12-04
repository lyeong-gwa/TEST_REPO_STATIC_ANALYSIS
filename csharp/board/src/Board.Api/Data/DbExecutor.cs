using System.Globalization;
using Board.Api.Config;
using Microsoft.Data.Sqlite;
using Microsoft.Extensions.Options;

namespace Board.Api.Data;

/// <summary>SQLite 공통 실행기. 호출마다 연결을 열고, 끝나면 바로 닫는다.</summary>
public sealed class DbExecutor
{
    private readonly string _connectionString;

    public DbExecutor(IOptions<BoardOptions> options)
    {
        string path = Path.GetFullPath(options.Value.DatabasePath);
        string? directory = Path.GetDirectoryName(path);
        if (!string.IsNullOrEmpty(directory))
        {
            Directory.CreateDirectory(directory);
        }
        var builder = new SqliteConnectionStringBuilder
        {
            DataSource = path,
            Mode = SqliteOpenMode.ReadWriteCreate,
            Pooling = false,
            ForeignKeys = true,
        };
        _connectionString = builder.ToString();
    }

    public string ConnectionString => _connectionString;

    public int Execute(string sql, Action<SqliteParameterCollection>? bind = null)
    {
        int affected;
        using (var connection = new SqliteConnection(_connectionString))
        {
            connection.Open();
            using (SqliteCommand command = connection.CreateCommand())
            {
                command.CommandText = sql;
                bind?.Invoke(command.Parameters);
                affected = command.ExecuteNonQuery();
            }
            connection.Close();
        }
        return affected;
    }

    public long Insert(string sql, Action<SqliteParameterCollection> bind)
    {
        long id;
        using (var connection = new SqliteConnection(_connectionString))
        {
            connection.Open();
            using (SqliteCommand command = connection.CreateCommand())
            {
                command.CommandText = sql;
                bind(command.Parameters);
                command.ExecuteNonQuery();
            }
            using (SqliteCommand identity = connection.CreateCommand())
            {
                identity.CommandText = "SELECT last_insert_rowid()";
                id = Convert.ToInt64(identity.ExecuteScalar(), CultureInfo.InvariantCulture);
            }
            connection.Close();
        }
        return id;
    }

    public List<T> Query<T>(string sql, Action<SqliteParameterCollection>? bind, Func<SqliteDataReader, T> map)
    {
        var results = new List<T>();
        using (var connection = new SqliteConnection(_connectionString))
        {
            connection.Open();
            using (SqliteCommand command = connection.CreateCommand())
            {
                command.CommandText = sql;
                bind?.Invoke(command.Parameters);
                using (SqliteDataReader reader = command.ExecuteReader())
                {
                    while (reader.Read())
                    {
                        results.Add(map(reader));
                    }
                }
            }
            connection.Close();
        }
        return results;
    }

    public T? QuerySingle<T>(string sql, Action<SqliteParameterCollection>? bind, Func<SqliteDataReader, T> map)
        where T : class
    {
        return Query(sql, bind, map).FirstOrDefault();
    }

    public long Scalar(string sql, Action<SqliteParameterCollection>? bind = null)
    {
        object? value;
        using (var connection = new SqliteConnection(_connectionString))
        {
            connection.Open();
            using (SqliteCommand command = connection.CreateCommand())
            {
                command.CommandText = sql;
                bind?.Invoke(command.Parameters);
                value = command.ExecuteScalar();
            }
            connection.Close();
        }
        return value == null || value is DBNull ? 0 : Convert.ToInt64(value, CultureInfo.InvariantCulture);
    }
}

/// <summary>DB 저장 값 변환. 일시는 UTC ISO-8601 문자열로 저장한다.</summary>
public static class DbValues
{
    public static string ToDb(DateTime value)
    {
        DateTime utc = value.Kind == DateTimeKind.Utc ? value : value.ToUniversalTime();
        return utc.ToString("O", CultureInfo.InvariantCulture);
    }

    public static object OrNull(object? value)
    {
        return value ?? DBNull.Value;
    }

    public static DateTime ParseDate(string value)
    {
        return DateTime.Parse(value, CultureInfo.InvariantCulture, DateTimeStyles.RoundtripKind);
    }
}

/// <summary>컬럼 이름으로 값을 읽는 확장 메서드.</summary>
public static class SqliteReaderExtensions
{
    public static string Str(this SqliteDataReader reader, string column)
    {
        return reader.GetString(reader.GetOrdinal(column));
    }

    public static string? NullableStr(this SqliteDataReader reader, string column)
    {
        int ordinal = reader.GetOrdinal(column);
        return reader.IsDBNull(ordinal) ? null : reader.GetString(ordinal);
    }

    public static long Long(this SqliteDataReader reader, string column)
    {
        return reader.GetInt64(reader.GetOrdinal(column));
    }

    public static long? NullableLong(this SqliteDataReader reader, string column)
    {
        int ordinal = reader.GetOrdinal(column);
        return reader.IsDBNull(ordinal) ? null : reader.GetInt64(ordinal);
    }

    public static int Int(this SqliteDataReader reader, string column)
    {
        return reader.GetInt32(reader.GetOrdinal(column));
    }

    public static bool Bool(this SqliteDataReader reader, string column)
    {
        return reader.GetInt64(reader.GetOrdinal(column)) != 0;
    }

    public static DateTime Date(this SqliteDataReader reader, string column)
    {
        return DbValues.ParseDate(reader.GetString(reader.GetOrdinal(column)));
    }
}
