using System.Security.Cryptography;
using Board.Api.Config;
using Board.Api.Domain;
using Board.Api.Repositories;
using Board.Api.Support;
using Microsoft.Data.Sqlite;
using Microsoft.Extensions.Options;

namespace Board.Api.Services;

/// <summary>첨부파일 저장/조회/삭제. 파일은 StorageRoot 아래에 임의 이름으로 저장한다.</summary>
public sealed class AttachmentService
{
    // [BadCode][BLK-14] 선언만 하고 어디서도 쓰지 않는 private 필드
    private static readonly string[] BlockedExtensions = { "exe", "bat", "cmd", "sh", "ps1" };

    private readonly AttachmentRepository _attachments;
    private readonly PostRepository _posts;
    private readonly MemberService _members;
    private readonly BoardOptions _options;
    private readonly TimeProvider _time;
    private readonly ILogger<AttachmentService> _logger;
    private readonly string _root;

    public AttachmentService(
        AttachmentRepository attachments,
        PostRepository posts,
        MemberService members,
        IOptions<BoardOptions> options,
        TimeProvider time,
        ILogger<AttachmentService> logger)
    {
        _attachments = attachments;
        _posts = posts;
        _members = members;
        _options = options.Value;
        _time = time;
        _logger = logger;
        _root = Path.GetFullPath(_options.StorageRoot);
        Directory.CreateDirectory(_root);
    }

    public Attachment Store(long? memberId, long postId, string fileName, string? contentType, Stream content)
    {
        Member member = _members.RequireActive(memberId);
        Post post = _posts.FindById(postId) ?? throw new NotFoundException("게시글을 찾을 수 없습니다.");
        if (post.AuthorId != member.Id && !member.IsAdmin)
        {
            throw new ForbiddenException("본인 글에만 첨부할 수 있습니다.");
        }
        string original = FileNames.Sanitize(fileName);
        string extension = FileNames.Extension(original);
        if (!_options.AllowedExtensions.Contains(extension))
        {
            throw Rejected(original, 0, "허용되지 않는 파일 형식입니다.");
        }
        string stored = FileNames.UniqueStoredName(_root, extension);
        // [BadCode][API-27] Path.Combine 은 두 번째 인자가 절대 경로이면 저장소 경로를 버림
        string path = Path.Combine(_root, stored);
        long written = 0;
        try
        {
            written = Copy(content, path);
        }
        finally
        {
            if (written > _options.MaxAttachmentBytes)
            {
                File.Delete(path);
                // [BadCode][EXC-01] finally 블록에서 예외를 던짐
                throw Rejected(original, written, "파일 크기 제한을 넘었습니다.");
            }
        }
        var attachment = new Attachment
        {
            PostId = post.Id,
            OriginalName = original,
            StoredName = stored,
            SizeBytes = written,
            ContentType = string.IsNullOrEmpty(contentType) ? "application/octet-stream" : contentType,
            CreatedAt = _time.GetUtcNow().UtcDateTime,
        };
        attachment.Id = _attachments.Insert(attachment);
        return attachment;
    }

    public Attachment Get(long id)
    {
        return _attachments.FindById(id) ?? throw new NotFoundException("첨부파일을 찾을 수 없습니다.");
    }

    public List<Attachment> ListByPost(long postId)
    {
        return _attachments.FindByPost(postId);
    }

    /// <summary>다운로드용 실제 경로.</summary>
    public string PathOf(Attachment attachment)
    {
        // [BadCode][API-27] Path.Combine 은 StoredName 이 절대 경로이면 저장소 경로를 버림
        string path = Path.Combine(_root, attachment.StoredName);
        if (!File.Exists(path))
        {
            throw new NotFoundException("첨부파일이 저장소에 없습니다.");
        }
        return path;
    }

    public void Delete(long? memberId, long id)
    {
        Member member = _members.RequireActive(memberId);
        Attachment attachment = Get(id);
        Post? post = _posts.FindById(attachment.PostId);
        if (post != null && post.AuthorId != member.Id && !member.IsAdmin)
        {
            throw new ForbiddenException("작성자 또는 관리자만 삭제할 수 있습니다.");
        }
        // [BadCode][API-27] Path.Combine 은 StoredName 이 절대 경로이면 저장소 경로를 버림
        string path = Path.Combine(_root, attachment.StoredName);
        try
        {
            File.Delete(path);
            // [BadCode][EXC-09] try 블록 안에 또 다른 try 를 중첩
            try
            {
                _attachments.Delete(attachment.Id);
            }
            catch (SqliteException ex)
            {
                throw new StorageException("첨부파일 정보를 지우지 못했습니다.", ex);
            }
        }
        catch (IOException ex)
        {
            throw new StorageException("첨부파일을 지우지 못했습니다.", ex);
        }
    }

    /// <summary>저장된 파일의 SHA-256 (소문자 hex).</summary>
    public string ComputeChecksum(long id)
    {
        string path = PathOf(Get(id));
        // [BadCode][RES-02] FileStream 을 열고 닫지 않음
        FileStream stream = File.OpenRead(path);
        byte[] hash = SHA256.HashData(stream);
        return Convert.ToHexString(hash).ToLowerInvariant();
    }

    /// <summary>DB 에 없는 저장소 파일(업로드 중 실패 등)을 지운다.</summary>
    public int CleanupOrphans()
    {
        var known = new HashSet<string>(_attachments.FindAllStoredNames(), StringComparer.Ordinal);
        int removed = 0;
        // [BadCode][COL-26] 조건에 맞는 파일만 처리하는데 Where 없이 foreach 안에서 거름
        foreach (string file in Directory.EnumerateFiles(_root))
        {
            if (!known.Contains(Path.GetFileName(file)))
            {
                // [BadCode][EXC-07] 비어 있는 try 블록 - 삭제 코드가 빠짐
                try
                {
                }
                catch (IOException ex)
                {
                    _logger.LogWarning(ex, "고아 파일 삭제 실패: {File}", file);
                }
                removed++;
            }
        }
        return removed;
    }

    private static long Copy(Stream content, string path)
    {
        try
        {
            using (var target = new FileStream(path, FileMode.CreateNew, FileAccess.Write))
            {
                content.CopyTo(target);
                long length = target.Length;
                target.Close();
                return length;
            }
        }
        // [BadCode][EXC-08] 일반 Exception 을 구체적인 IOException 보다 먼저 처리
        catch (Exception ex) when (ex is not OutOfMemoryException)
        {
            throw new StorageException("첨부파일을 저장하지 못했습니다.", ex);
        }
        catch (IOException ex)
        {
            throw new StorageException("첨부파일 저장 중 입출력 오류가 났습니다.", ex);
        }
    }

    // [BadCode][BLK-13] size 파라미터를 받기만 하고 사용하지 않음
    private InvalidInputException Rejected(string fileName, long size, string reason)
    {
        _logger.LogWarning("첨부 거부: {File} - {Reason}", fileName, reason);
        return new InvalidInputException(reason);
    }
}
