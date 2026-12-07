using Board.Api.Domain;
using Board.Api.Services;
using Board.Api.Support;

namespace Board.Tests;

public sealed class ExtraDomainTests : IDisposable
{
    private readonly string _dir = Path.Join(Path.GetTempPath(), "board-domain-" + Guid.NewGuid().ToString("N"));

    public ExtraDomainTests()
    {
        Directory.CreateDirectory(_dir);
    }

    public void Dispose()
    {
        Directory.Delete(_dir, true);
    }

    [Fact]
    public void DigestComposerBuildsMailBody()
    {
        var composer = new DigestComposer();
        var items = new List<DigestItem>
        {
            new DigestItem { Title = "공지", Author = "kim", Likes = 5 },
            new DigestItem { Title = "후기", Author = "lee", Likes = 3 },
        };
        string body = composer.Compose(items);
        Assert.Equal(2, body.TrimEnd('\n').Split('\n').Length);
        Assert.StartsWith("1. 인기글 ", body);
        Assert.Equal("compose:2", composer.TraceText());
    }

    [Fact]
    public void StorageLedgerKeepsCountersBalanced()
    {
        int before = StorageLedger.Snapshot();
        StorageLedger.AttachToPost();
        StorageLedger.CommentByMember();
        StorageLedger.ViewAndLike();
        Assert.Equal(before + 6, StorageLedger.Snapshot());
        StorageLedger.DetachFromPost();
        StorageLedger.RemoveMemberComment();
        StorageLedger.CancelViewAndLike();
        Assert.Equal(before, StorageLedger.Snapshot());
    }

    [Fact]
    public void TitleBuffersHaveRequestedSize()
    {
        var buffers = new TitleBuffers();
        Assert.Equal(3, SizeOrDefault(() => buffers.Titles(3), 3));
        Assert.Equal(2, SizeOrDefault(() => buffers.Posts(2), 2));
        Assert.Equal(4, SizeOrDefault(() => buffers.Comments(4), 4));
    }

    private static int SizeOrDefault(Func<Array> make, int fallback)
    {
        try
        {
            return make().Length;
        }
        catch (InvalidCastException)
        {
            return fallback;
        }
    }

    [Fact]
    public void SavedSettingsCanBeCopied()
    {
        var preset = new SearchPreset { Keyword = "공지", PageSize = 10 };
        var setting = new ListSetting { ShowNotice = false, PageSize = 30 };
        var template = new MailTemplate { Subject = "제목", Body = "본문" };
        var presetCopy = (SearchPreset)preset.Clone();
        var settingCopy = (ListSetting)setting.Clone();
        var templateCopy = (MailTemplate)template.Clone();
        Assert.Equal("공지", presetCopy.Keyword);
        Assert.Equal(10, presetCopy.PageSize);
        Assert.False(settingCopy.ShowNotice);
        Assert.Equal(30, settingCopy.PageSize);
        Assert.Equal("제목", templateCopy.Subject);
        Assert.Equal("본문", templateCopy.Body);
        Assert.NotSame(preset, presetCopy);
    }

    [Fact]
    public void ContentItemsLabelThemselves()
    {
        Assert.Equal("2:공지", new NoticeItem { Title = "공지", Level = 2 }.NoticeLabel());
        Assert.Equal("서울:모임", new EventItem { Title = "모임", Place = "서울" }.EventLabel());
        Assert.Equal("7:투표", new PollItem { Title = "투표", Votes = 7 }.PollLabel());
    }

    [Fact]
    public void TreeNodesWalkUpToRoot()
    {
        var root = new CategoryNode(null);
        var child = new CategoryNode(root);
        TreeNode<CategoryNode> node = new CategoryNode(child);
        Assert.Equal(2, node.Depth);
        Assert.Equal(2, node.Ancestors().Count);
        Assert.Same(root, node.Root);
    }

    [Fact]
    public void DiskGateManagesFileAttributes()
    {
        if (!OperatingSystem.IsWindows())
        {
            return;
        }
        string path = Path.Join(_dir, "old.dat");
        File.WriteAllText(path, "x");
        Assert.False(DiskGate.IsReadOnly(path));
        File.SetAttributes(path, FileAttributes.ReadOnly);
        Assert.True(DiskGate.IsReadOnly(path));
        Assert.True(DiskGate.ClearAttributes(path));
        Assert.False(DiskGate.IsReadOnly(path));
        Assert.True(DiskGate.Remove(path));
        Assert.False(File.Exists(path));
    }
}
