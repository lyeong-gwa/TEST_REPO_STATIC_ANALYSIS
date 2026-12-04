using Board.Api.Config;
using Board.Api.Data;
using Board.Api.Web;

namespace Board.Api;

/// <summary>게시판 API 진입점.</summary>
public class Program
{
    public static void Main(string[] args)
    {
        WebApplication app = BuildApp(args);
        app.Run();
    }

    public static WebApplication BuildApp(string[] args)
    {
        WebApplicationBuilder builder = WebApplication.CreateBuilder(args);
        builder.Services.AddControllers();
        builder.Services.AddBoard(builder.Configuration);

        WebApplication app = builder.Build();
        app.UseMiddleware<ErrorHandlingMiddleware>();
        app.UseMiddleware<AdminIpFilterMiddleware>();
        app.MapControllers();

        app.Services.GetRequiredService<SchemaInitializer>().Initialize();
        app.Services.GetRequiredService<DemoDataSeeder>().Seed();
        return app;
    }
}
