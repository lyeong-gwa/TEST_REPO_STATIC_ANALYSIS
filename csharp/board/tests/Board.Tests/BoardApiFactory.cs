using Board.Api;
using Microsoft.AspNetCore.Hosting;
using Microsoft.AspNetCore.Mvc.Testing;

namespace Board.Tests;

/// <summary>임시 DB/저장소를 쓰는 통합 테스트용 호스트.</summary>
public sealed class BoardApiFactory : WebApplicationFactory<Program>
{
    private readonly string _root = Path.Combine(Path.GetTempPath(), "board-api-" + Guid.NewGuid().ToString("N"));

    protected override void ConfigureWebHost(IWebHostBuilder builder)
    {
        builder.UseEnvironment("Testing");
        builder.UseSetting("Board:DatabasePath", Path.Combine(_root, "board.db"));
        builder.UseSetting("Board:StorageRoot", Path.Combine(_root, "storage"));
    }

    protected override void Dispose(bool disposing)
    {
        base.Dispose(disposing);
        if (disposing && Directory.Exists(_root))
        {
            Directory.Delete(_root, true);
        }
    }
}
