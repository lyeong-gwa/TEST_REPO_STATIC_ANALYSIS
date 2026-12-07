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
