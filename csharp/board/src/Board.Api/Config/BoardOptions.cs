namespace Board.Api.Config;

/// <summary>appsettings.json 의 "Board" 섹션.</summary>
public sealed class BoardOptions
{
    public const string SectionName = "Board";

    public string DatabasePath { get; set; } = "data/board.db";

    public string StorageRoot { get; set; } = "data/storage";

    public long MaxAttachmentBytes { get; set; } = 5 * 1024 * 1024;

    public List<string> AllowedExtensions { get; set; } = new List<string>();

    public int ViewFlushIntervalSeconds { get; set; } = 30;

    /// <summary>true 이면 감사 로그 저장 실패 시 요청 자체를 실패시킨다.</summary>
    public bool StrictAudit { get; set; }

    public List<string> AdminAllowedIps { get; set; } = new List<string>();

    public PushGatewayOptions PushGateway { get; set; } = new PushGatewayOptions();

    public MailOptions Mail { get; set; } = new MailOptions();

    public LegacyReportOptions LegacyReport { get; set; } = new LegacyReportOptions();

    public DemoOptions Demo { get; set; } = new DemoOptions();
}

/// <summary>모바일 푸시 게이트웨이 (내부 TCP 프로토콜).</summary>
public sealed class PushGatewayOptions
{
    public bool Enabled { get; set; }

    public string Host { get; set; } = "";

    public int Port { get; set; } = 7070;
}

/// <summary>알림 메일 발송용 SMTP 서버.</summary>
public sealed class MailOptions
{
    public bool Enabled { get; set; }

    public string Host { get; set; } = "";

    public int Port { get; set; } = 25;

    public string From { get; set; } = "board@example.com";
}

/// <summary>통계를 적재하는 레거시 MSSQL 리포트 DB.</summary>
public sealed class LegacyReportOptions
{
    public bool Enabled { get; set; }

    public string ConnectionString { get; set; } = "";
}

/// <summary>데모/개발 환경용 초기 데이터.</summary>
public sealed class DemoOptions
{
    public bool SeedData { get; set; } = true;

    /// <summary>비어 있으면 데모 관리자 계정을 만들지 않는다.</summary>
    public string AdminPassword { get; set; } = "";

    /// <summary>데모 관리자 본인확인 값. 환경 변수 Board__Demo__ResidentNo 로 주입한다.</summary>
    public string ResidentNo { get; set; } = "";
}
