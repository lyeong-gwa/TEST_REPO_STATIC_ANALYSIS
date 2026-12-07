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
    // [GoodCode][BLK-14] 쓰지 않는 private 필드를 제거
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
        // [GoodCode][API-27] Path.Join 은 앞 인자를 버리지 않고 이어 붙임
        string path = Path.Join(_root, stored);
        long written = 0;
        written = Copy(content, path);
        // [GoodCode][EXC-01] 크기 검사와 예외는 finally 없이 일반 흐름에서 처리
        if (written > _options.MaxAttachmentBytes)
        {
            File.Delete(path);
            throw Rejected(original, written, "파일 크기 제한을 넘었습니다.");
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
        // [GoodCode][API-27] Path.Join 은 앞 인자를 버리지 않고 이어 붙임
        string path = Path.Join(_root, attachment.StoredName);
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
        // [GoodCode][API-27] Path.Join 은 앞 인자를 버리지 않고 이어 붙임
        string path = Path.Join(_root, attachment.StoredName);
        // [GoodCode][EXC-09] 파일 삭제와 DB 삭제를 각각 별도의 try 로 분리
        try
        {
            File.Delete(path);
        }
        catch (IOException ex)
        {
            throw new StorageException("첨부파일을 지우지 못했습니다.", ex);
        }
        try
        {
            _attachments.Delete(attachment.Id);
        }
        catch (SqliteException ex)
        {
            throw new StorageException("첨부파일 정보를 지우지 못했습니다.", ex);
        }
    }

    /// <summary>저장된 파일의 SHA-256 (소문자 hex).</summary>
    public string ComputeChecksum(long id)
    {
        string path = PathOf(Get(id));
        byte[] hash;
        // [GoodCode][RES-02] using 블록 + Close 로 FileStream 을 해제
        using (FileStream stream = File.OpenRead(path))
        {
            hash = SHA256.HashData(stream);
            stream.Close();
        }
        return Convert.ToHexString(hash).ToLowerInvariant();
    }

    /// <summary>DB 에 없는 저장소 파일(업로드 중 실패 등)을 지운다.</summary>
    public int CleanupOrphans()
    {
        var known = new HashSet<string>(_attachments.FindAllStoredNames(), StringComparer.Ordinal);
        int removed = 0;
        // [GoodCode][COL-26] Where 로 삭제 대상 파일을 먼저 걸러냄
        foreach (string file in Directory.EnumerateFiles(_root).Where(f => !known.Contains(Path.GetFileName(f))))
        {
            if (!known.Contains(Path.GetFileName(file)))
            {
                // [GoodCode][EXC-07] try 블록에서 실제로 파일을 삭제
                try
                {
                    File.Delete(file);
                    removed++;
                }
                catch (IOException ex)
                {
                    _logger.LogWarning(ex, "고아 파일 삭제 실패: {File}", file);
                }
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
        catch (IOException ex)
        {
            throw new StorageException("첨부파일 저장 중 입출력 오류가 났습니다.", ex);
        }
        // [GoodCode][EXC-08] 일반 Exception 은 catch 체인의 마지막에서 처리
        catch (Exception ex) when (ex is not OutOfMemoryException)
        {
            throw new StorageException("첨부파일을 저장하지 못했습니다.", ex);
        }
    }

    // [GoodCode][BLK-13] 모든 파라미터를 로그에 사용
    private InvalidInputException Rejected(string fileName, long size, string reason)
    {
        _logger.LogWarning("첨부 거부: {File} ({Size} bytes) - {Reason}", fileName, size, reason);
        return new InvalidInputException(reason);
    }
}
