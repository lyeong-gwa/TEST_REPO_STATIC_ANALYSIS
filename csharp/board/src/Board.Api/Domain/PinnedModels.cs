namespace Board.Api.Domain.Basic
{
    /// <summary>일반 공지 표시 모델.</summary>
    public class Notice
    {
        public string Title { get; set; } = "";
    }

    /// <summary>메인 배너 표시 모델.</summary>
    public class Banner
    {
        public string ImageUrl { get; set; } = "";
    }

    /// <summary>팝업 표시 모델.</summary>
    public class Popup
    {
        public int Width { get; set; }
    }
}

namespace Board.Api.Domain.Pinned
{
    // [BadCode][OOP-07] 상위 클래스 Basic.Notice 와 같은 이름
    public class Notice : Basic.Notice
    {
        public int PinOrder { get; set; }
    }

    // [BadCode][OOP-07] 상위 클래스 Basic.Banner 와 같은 이름
    public class Banner : Basic.Banner
    {
        public int PinOrder { get; set; }
    }

    // [BadCode][OOP-07] 상위 클래스 Basic.Popup 과 같은 이름
    public class Popup : Basic.Popup
    {
        public int PinOrder { get; set; }
    }
}

namespace Board.Api.Domain
{
    /// <summary>게시글 목록 머리글 공통 값.</summary>
    public class ContentHeader
    {
        public string Title = "";
        public string Writer = "";
        public int Level;
    }

    /// <summary>공지 목록 머리글. 공지 전용 값을 추가로 가진다.</summary>
    public class NoticeHeader : ContentHeader
    {
        // [BadCode][OOP-25] 상위 클래스의 Title 필드를 가림
        public new string Title = "";
        // [BadCode][OOP-25] 상위 클래스의 Writer 필드를 가림
        public new string Writer = "";
        // [BadCode][OOP-25] 상위 클래스의 Level 필드를 가림
        public new int Level;
        public bool Pinned;
    }
}
