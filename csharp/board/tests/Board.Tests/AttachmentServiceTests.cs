using System.Security.Cryptography;
using System.Text;
using Board.Api.Domain;
using Board.Api.Services;

namespace Board.Tests;

public sealed class AttachmentServiceTests : IDisposable
{
    private readonly TestBoard _board = new TestBoard();

    public void Dispose()
    {
        _board.Dispose();
    }

    [Fact]
    public void Store_checksum_and_delete()
    {
        Member author = _board.Join("writer");
        Post post = _board.Write(author, "첨부", "본문");
        byte[] bytes = Encoding.UTF8.GetBytes("hello attachment");

        Attachment attachment;
        using (var content = new MemoryStream(bytes))
        {
            attachment = _board.AttachmentService.Store(author.Id, post.Id, "note.TXT", "text/plain", content);
        }
        Assert.Equal("note.TXT", attachment.OriginalName);
        Assert.Equal(bytes.Length, attachment.SizeBytes);
        Assert.Equal(Convert.ToHexString(SHA256.HashData(bytes)).ToLowerInvariant(), _board.AttachmentService.ComputeChecksum(attachment.Id));

        string path = _board.AttachmentService.PathOf(attachment);
        _board.AttachmentService.Delete(author.Id, attachment.Id);
        Assert.False(File.Exists(path));
        Assert.Empty(_board.AttachmentService.ListByPost(post.Id));
    }

    [Fact]
    public void Rejects_bad_extension_size_and_stranger()
    {
        Member author = _board.Join("writer");
        Member stranger = _board.Join("stranger");
        Post post = _board.Write(author, "첨부", "본문");

        using (var content = new MemoryStream(new byte[10]))
        {
            Assert.Throws<InvalidInputException>(() => _board.AttachmentService.Store(author.Id, post.Id, "run.exe", null, content));
        }
        using (var content = new MemoryStream(new byte[2048]))
        {
            Assert.Throws<InvalidInputException>(() => _board.AttachmentService.Store(author.Id, post.Id, "big.png", null, content));
        }
        using (var content = new MemoryStream(new byte[10]))
        {
            Assert.Throws<ForbiddenException>(() => _board.AttachmentService.Store(stranger.Id, post.Id, "a.png", null, content));
        }
        Assert.Empty(Directory.EnumerateFiles(_board.Settings.StorageRoot));
    }
}
