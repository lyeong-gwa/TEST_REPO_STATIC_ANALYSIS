using Board.Api.Domain;

namespace Board.Api.Support;

/// <summary>목록 화면에 쓸 고정 크기 버퍼를 만든다.</summary>
public sealed class TitleBuffers
{
    public string[] Titles(int count)
    {
        // [GoodCode][TYP-23] 처음부터 string[] 로 생성
        string[] buffer = new string[count];
        return buffer;
    }

    public Post[] Posts(int count)
    {
        // [GoodCode][TYP-23] 처음부터 Post[] 로 생성
        Post[] buffer = new Post[count];
        return buffer;
    }

    public Comment[] Comments(int count)
    {
        // [GoodCode][TYP-23] 처음부터 Comment[] 로 생성
        Comment[] buffer = new Comment[count];
        return buffer;
    }
}
