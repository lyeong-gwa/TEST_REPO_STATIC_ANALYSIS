using Board.Api.Data;
using Board.Api.Domain;
using Microsoft.Data.Sqlite;

namespace Board.Api.Repositories;

/// <summary>categories 테이블.</summary>
public sealed class CategoryRepository
{
    private const string Columns = "id, code, name, sort_order, writable";

    private readonly DbExecutor _db;

    public CategoryRepository(DbExecutor db)
    {
        _db = db;
    }

    public List<Category> FindAll()
    {
        return _db.Query("SELECT " + Columns + " FROM categories ORDER BY sort_order, id", null, Map);
    }

    public Category? FindByCode(string code)
    {
        return _db.QuerySingle(
            "SELECT " + Columns + " FROM categories WHERE code = $code",
            p => p.AddWithValue("$code", code),
            Map);
    }

    public Category? FindById(long id)
    {
        return _db.QuerySingle(
            "SELECT " + Columns + " FROM categories WHERE id = $id",
            p => p.AddWithValue("$id", id),
            Map);
    }

    public long Count()
    {
        return _db.Scalar("SELECT COUNT(*) FROM categories");
    }

    public long Insert(Category category)
    {
        return _db.Insert(
            "INSERT INTO categories (code, name, sort_order, writable) VALUES ($code, $name, $sort, $writable)",
            p =>
            {
                p.AddWithValue("$code", category.Code);
                p.AddWithValue("$name", category.Name);
                p.AddWithValue("$sort", category.SortOrder);
                p.AddWithValue("$writable", category.Writable);
            });
    }

    private static Category Map(SqliteDataReader reader)
    {
        return new Category
        {
            Id = reader.Long("id"),
            Code = reader.Str("code"),
            Name = reader.Str("name"),
            SortOrder = reader.Int("sort_order"),
            Writable = reader.Bool("writable"),
        };
    }
}
