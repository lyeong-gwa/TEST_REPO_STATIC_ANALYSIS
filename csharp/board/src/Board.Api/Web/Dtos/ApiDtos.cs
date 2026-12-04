using Board.Api.Domain;
using Board.Api.Support;

namespace Board.Api.Web.Dtos;

public sealed record MemberJoinRequest(string? LoginId, string? Password, string? Nickname, string? Email);

public sealed record LoginRequest(string? LoginId, string? Password);

public sealed record IdentityRequest(string? ResidentNo);

public sealed record RoleChangeRequest(string? Role);

public sealed record MemberResponse(
    long Id,
    string LoginId,
    string Nickname,
    string Email,
    string Role,
    string RoleLabel,
    bool IdentityVerified,
    DateTime CreatedAt)
{
    public static MemberResponse From(Member member)
    {
        return new MemberResponse(
            member.Id,
            member.LoginId,
            member.Nickname,
            PrivacyMasker.MaskEmail(member.Email),
            member.Role.ToString(),
            MemberRoles.Label(member.Role),
            member.IdentityVerified,
            member.CreatedAt);
    }
}

public sealed record ErrorResponse(string Code, string Message);

public sealed record CategoryRequest(string? Code, string? Name, int SortOrder);

public sealed record CategoryResponse(long Id, string Code, string Name, int SortOrder, bool Writable)
{
    public static CategoryResponse From(Category category)
    {
        return new CategoryResponse(category.Id, category.Code, category.Name, category.SortOrder, category.Writable);
    }
}

public sealed record AttachmentResponse(long Id, long PostId, string OriginalName, long SizeBytes, string ContentType, DateTime CreatedAt)
{
    public static AttachmentResponse From(Attachment attachment)
    {
        return new AttachmentResponse(
            attachment.Id,
            attachment.PostId,
            attachment.OriginalName,
            attachment.SizeBytes,
            attachment.ContentType,
            attachment.CreatedAt);
    }
}

public sealed record ArchiveRequest(int OlderThanDays);
