using Board.Api.Domain;

namespace Board.Api.Support;

/// <summary>목록 화면에 쓸 고정 크기 버퍼를 만든다.</summary>
public sealed class TitleBuffers
{
    public string[] Titles(int count)
    {
        // [BadCode][TYP-23] object[] 를 string[] 로 캐스팅하면 항상 실패
        string[] buffer = (string[])new object[count];
        return buffer;
    }

    public Post[] Posts(int count)
    {
        // [BadCode][TYP-23] object[] 를 Post[] 로 캐스팅하면 항상 실패
        Post[] buffer = (Post[])new object[count];
        return buffer;
    }

    public Comment[] Comments(int count)
    {
        // [BadCode][TYP-23] object[] 를 Comment[] 로 캐스팅하면 항상 실패
        Comment[] buffer = (Comment[])new object[count];
        return buffer;
    }
}
