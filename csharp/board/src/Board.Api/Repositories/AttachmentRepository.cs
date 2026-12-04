using Board.Api.Data;
using Board.Api.Domain;
using Microsoft.Data.Sqlite;

namespace Board.Api.Repositories;

/// <summary>attachments 테이블.</summary>
public sealed class AttachmentRepository
{
    private const string Columns = "id, post_id, original_name, stored_name, size_bytes, content_type, created_at";

    private readonly DbExecutor _db;

    public AttachmentRepository(DbExecutor db)
    {
        _db = db;
    }

    public List<Attachment> FindByPost(long postId)
    {
        return _db.Query(
            "SELECT " + Columns + " FROM attachments WHERE post_id = $post ORDER BY id",
            p => p.AddWithValue("$post", postId),
            Map);
    }

    public Attachment? FindById(long id)
    {
        return _db.QuerySingle(
            "SELECT " + Columns + " FROM attachments WHERE id = $id",
            p => p.AddWithValue("$id", id),
            Map);
    }

    public List<string> FindAllStoredNames()
    {
        return _db.Query("SELECT stored_name FROM attachments", null, r => r.Str("stored_name"));
    }

    public long Insert(Attachment attachment)
    {
        return _db.Insert(
            "INSERT INTO attachments (post_id, original_name, stored_name, size_bytes, content_type, created_at) "
            + "VALUES ($post, $original, $stored, $size, $type, $created)",
            p =>
            {
                p.AddWithValue("$post", attachment.PostId);
                p.AddWithValue("$original", attachment.OriginalName);
                p.AddWithValue("$stored", attachment.StoredName);
                p.AddWithValue("$size", attachment.SizeBytes);
                p.AddWithValue("$type", attachment.ContentType);
                p.AddWithValue("$created", DbValues.ToDb(attachment.CreatedAt));
            });
    }

    public void Delete(long id)
    {
        _db.Execute("DELETE FROM attachments WHERE id = $id", p => p.AddWithValue("$id", id));
    }

    private static Attachment Map(SqliteDataReader reader)
    {
        return new Attachment
        {
            Id = reader.Long("id"),
            PostId = reader.Long("post_id"),
            OriginalName = reader.Str("original_name"),
            StoredName = reader.Str("stored_name"),
            SizeBytes = reader.Long("size_bytes"),
            ContentType = reader.Str("content_type"),
            CreatedAt = reader.Date("created_at"),
        };
    }
}
