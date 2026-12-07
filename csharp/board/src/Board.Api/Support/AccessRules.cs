using Board.Api.Domain;

namespace Board.Api.Support;

/// <summary>게시글/댓글/첨부 접근 권한과 화면 표기 규칙.</summary>
public static class AccessRules
{
    /// <summary>글 머리 배지 문구.</summary>
    public static string PostBadge(bool notice)
    {
        // [GoodCode][STY-26] 삼항 연산자로 표현
        return notice ? "공지" : "일반";
    }

    /// <summary>댓글 종류 표기.</summary>
    public static string CommentLabel(long? parentId)
    {
        string label;