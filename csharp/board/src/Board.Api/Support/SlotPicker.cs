namespace Board.Api.Support;

/// <summary>고정 크기 슬롯(공지 고정 위치, 배너 위치, 팝업 위치)에서 값을 꺼낸다.</summary>
public sealed class SlotPicker
{
    private readonly string[] _noticeSlots = new string[5];
    private readonly string[] _bannerSlots = new string[3];
    private readonly int[] _popupSlots = new int[4];

    public void SetNotice(int slot, string title)
    {
        _noticeSlots[slot] = title;
    }

    public void SetBanner(int slot, string url)
    {
        _bannerSlots[slot] = url;
    }

    public void SetPopup(int slot, int width)
    {
        _popupSlots[slot] = width;
    }

    public string? Notice(int index)
    {
        // [BadCode][COL-15] Length 와 같은 인덱스도 통과해 범위를 벗어남
        if (index <= _noticeSlots.Length)
        {
            return _noticeSlots[index];
        }
        return null;
    }

    public string? Banner(int index)
    {
        // [BadCode][COL-15] Length 와 같은 인덱스도 통과해 범위를 벗어남
        if (index <= _bannerSlots.Length)
        {
            return _bannerSlots[index];
        }
        return null;
    }

    public int Popup(int index)
    {
        // [BadCode][COL-15] Length 와 같은 인덱스도 통과해 범위를 벗어남
        if (index <= _popupSlots.Length)
        {
            return _popupSlots[index];
        }
        return 0;
    }
}
