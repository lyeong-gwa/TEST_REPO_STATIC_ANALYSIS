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
    // [GoodCode][OOP-07] 상단 고정 공지임을 드러내는 이름
    public class PinnedNotice : Basic.Notice
    {
        public int PinOrder { get; set; }
    }

    // [GoodCode][OOP-07] 상단 고정 배너임을 드러내는 이름
    public class PinnedBanner : Basic.Banner
    {
        public int PinOrder { get; set; }
    }

    // [GoodCode][OOP-07] 상단 고정 팝업임을 드러내는 이름
    public class PinnedPopup : Basic.Popup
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
        // [GoodCode][OOP-25] 다른 이름의 필드 사용
        public string NoticeTitle = "";
        // [GoodCode][OOP-25] 다른 이름의 필드 사용
        public string NoticeWriter = "";
        // [GoodCode][OOP-25] 다른 이름의 필드 사용
        public int NoticeLevel;
        public bool Pinned;
    }
}
