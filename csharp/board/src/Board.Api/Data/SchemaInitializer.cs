using System.Diagnostics;

namespace Board.Api.Data;

/// <summary>기동 시 테이블을 만든다 (이미 있으면 건너뜀).</summary>
public sealed class SchemaInitializer
{
    private const string Schema = """
        CREATE TABLE IF NOT EXISTS members (
            id                 INTEGER PRIMARY KEY AUTOINCREMENT,
            login_id           TEXT    NOT NULL UNIQUE,
            nickname           TEXT    NOT NULL,
            email              TEXT    NOT NULL,
            password_hash      TEXT    NOT NULL,
            role               TEXT    NOT NULL,
            active             INTEGER NOT NULL DEFAULT 1,
            resident_no_masked TEXT,
            created_at         TEXT    NOT NULL,
            updated_at         TEXT    NOT NULL
        );
        CREATE TABLE IF NOT EXISTS categories (
            id         INTEGER PRIMARY KEY AUTOINCREMENT,
            code       TEXT    NOT NULL UNIQUE,
            name       TEXT    NOT NULL,
            sort_order INTEGER NOT NULL,
            writable   INTEGER NOT NULL DEFAULT 1
        );
        CREATE TABLE IF NOT EXISTS posts (
            id          INTEGER PRIMARY KEY AUTOINCREMENT,
            category_id INTEGER NOT NULL REFERENCES categories (id),
            author_id   INTEGER NOT NULL REFERENCES members (id),
            title       TEXT    NOT NULL,
            content     TEXT    NOT NULL,
            status      TEXT    NOT NULL,
            view_count  INTEGER NOT NULL DEFAULT 0,
            like_count  INTEGER NOT NULL DEFAULT 0,
            notice      INTEGER NOT NULL DEFAULT 0,
            tags        TEXT,
            created_at  TEXT    NOT NULL,
            updated_at  TEXT    NOT NULL
        );
        CREATE INDEX IF NOT EXISTS ix_posts_category ON posts (category_id, status);
        CREATE TABLE IF NOT EXISTS comments (
            id         INTEGER PRIMARY KEY AUTOINCREMENT,
            post_id    INTEGER NOT NULL REFERENCES posts (id),
            author_id  INTEGER NOT NULL REFERENCES members (id),
            parent_id  INTEGER REFERENCES comments (id),
            content    TEXT    NOT NULL,
            deleted    INTEGER NOT NULL DEFAULT 0,
            created_at TEXT    NOT NULL
        );
        CREATE TABLE IF NOT EXISTS attachments (
            id            INTEGER PRIMARY KEY AUTOINCREMENT,
            post_id       INTEGER NOT NULL REFERENCES posts (id),
            original_name TEXT    NOT NULL,
            stored_name   TEXT    NOT NULL UNIQUE,
            size_bytes    INTEGER NOT NULL,
            content_type  TEXT    NOT NULL,
            created_at    TEXT    NOT NULL
        );
        CREATE TABLE IF NOT EXISTS post_likes (
            post_id   INTEGER NOT NULL REFERENCES posts (id),
            member_id INTEGER NOT NULL REFERENCES members (id),
            PRIMARY KEY (post_id, member_id)
        );
        CREATE TABLE IF NOT EXISTS audit_events (
            id          INTEGER PRIMARY KEY AUTOINCREMENT,
            actor_id    INTEGER,
            action      TEXT NOT NULL,
            target      TEXT,
            client_ip   TEXT,
            occurred_at TEXT NOT NULL
        );
        """;

    private readonly DbExecutor _db;
    private readonly ILogger<SchemaInitializer> _logger;

    public SchemaInitializer(DbExecutor db, ILogger<SchemaInitializer> logger)
    {
        _db = db;
        _logger = logger;
    }

    public void Initialize()
    {
        Stopwatch watch = Stopwatch.StartNew();
        try
        {
            _db.Execute(Schema);
        }
        // [GoodCode][EXC-06] finally 에서 소요 시간을 기록
        finally
        {
            watch.Stop();
            _logger.LogInformation("스키마 확인 완료 ({Elapsed} ms)", watch.ElapsedMilliseconds);
        }
    }
}
