using Board.Api.Data;
using Board.Api.Domain;
using Microsoft.Data.Sqlite;

namespace Board.Api.Repositories;

/// <summary>members 테이블.</summary>
public sealed class MemberRepository
{
    private const string Columns =
        "id, login_id, nickname, email, password_hash, role, active, resident_no_masked, created_at, updated_at";

    private readonly DbExecutor _db;

    public MemberRepository(DbExecutor db)
    {
        _db = db;
    }

    public Member? FindById(long id)
    {
        return _db.QuerySingle(
            "SELECT " + Columns + " FROM members WHERE id = $id",
            p => p.AddWithValue("$id", id),
            Map);
    }

    public Member? FindByLoginId(string loginId)
    {
        return _db.QuerySingle(
            "SELECT " + Columns + " FROM members WHERE login_id = $login",
            p => p.AddWithValue("$login", loginId),
            Map);
    }

    public bool ExistsByLoginId(string loginId)
    {
        return _db.Scalar(
            "SELECT COUNT(*) FROM members WHERE login_id = $login",
            p => p.AddWithValue("$login", loginId)) > 0;
    }

    public List<Member> FindPage(int offset, int limit)
    {
        return _db.Query(
            "SELECT " + Columns + " FROM members ORDER BY id LIMIT $limit OFFSET $offset",
            p =>
            {
                p.AddWithValue("$limit", limit);
                p.AddWithValue("$offset", offset);
            },
            Map);
    }

    public long Count()
    {
        return _db.Scalar("SELECT COUNT(*) FROM members");
    }

    public long Insert(Member member)
    {
        return _db.Insert(
            "INSERT INTO members (login_id, nickname, email, password_hash, role, active, resident_no_masked, created_at, updated_at) "
            + "VALUES ($login, $nickname, $email, $hash, $role, $active, $resident, $created, $updated)",
            p =>
            {
                p.AddWithValue("$login", member.LoginId);
                p.AddWithValue("$nickname", member.Nickname);
                p.AddWithValue("$email", member.Email);
                p.AddWithValue("$hash", member.PasswordHash);
                p.AddWithValue("$role", member.Role.ToString());
                p.AddWithValue("$active", member.Active);
                p.AddWithValue("$resident", DbValues.OrNull(member.ResidentNoMasked));
                p.AddWithValue("$created", DbValues.ToDb(member.CreatedAt));
                p.AddWithValue("$updated", DbValues.ToDb(member.UpdatedAt));
            });
    }

    public void UpdateRole(long id, MemberRole role, DateTime now)
    {
        _db.Execute(
            "UPDATE members SET role = $role, updated_at = $now WHERE id = $id",
            p =>
            {
                p.AddWithValue("$role", role.ToString());
                p.AddWithValue("$now", DbValues.ToDb(now));
                p.AddWithValue("$id", id);
            });
    }

    public void UpdateResidentNo(long id, string masked, DateTime now)
    {
        _db.Execute(
            "UPDATE members SET resident_no_masked = $masked, updated_at = $now WHERE id = $id",
            p =>
            {
                p.AddWithValue("$masked", masked);
                p.AddWithValue("$now", DbValues.ToDb(now));
                p.AddWithValue("$id", id);
            });
    }

    public void Deactivate(long id, DateTime now)
    {
        _db.Execute(
            "UPDATE members SET active = 0, updated_at = $now WHERE id = $id",
            p =>
            {
                p.AddWithValue("$now", DbValues.ToDb(now));
                p.AddWithValue("$id", id);
            });
    }

    private static Member Map(SqliteDataReader reader)
    {
        MemberRoles.TryParse(reader.Str("role"), out MemberRole role);
        return new Member
        {
            Id = reader.Long("id"),
            LoginId = reader.Str("login_id"),
            Nickname = reader.Str("nickname"),
            Email = reader.Str("email"),
            PasswordHash = reader.Str("password_hash"),
            Role = role,
            Active = reader.Bool("active"),
            ResidentNoMasked = reader.NullableStr("resident_no_masked"),
            CreatedAt = reader.Date("created_at"),
            UpdatedAt = reader.Date("updated_at"),
        };
    }
}
