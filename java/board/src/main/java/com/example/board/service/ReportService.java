package com.example.board.service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.example.board.config.AppProperties;
import com.example.board.domain.Post;
import com.example.board.repository.DailyCount;
import com.example.board.support.CountingOutputStream;
import com.example.board.support.CsvWriter;
import com.example.board.support.DateUtils;
import com.example.board.support.PageQuery;

/**
 * 관리자용 리포트: 게시글 CSV 내보내기와 월간 요약 텍스트.
 */
@Service
public class ReportService {

    private static final Logger log = LoggerFactory.getLogger(ReportService.class);
    private static final int EXPORT_PAGE_SIZE = 500;
    private static final int PAGES_PER_FLUSH = 10;
    private static final int AVERAGE_SCALE = 2;
    private static final List<String> CSV_HEADER =
            List.of("id", "title", "author_id", "views", "likes", "created_at");

    private final PostService postService;
    private final StatisticsService statisticsService;
    private final AppProperties properties;
    private final Clock clock;

    public ReportService(PostService postService, StatisticsService statisticsService, AppProperties properties,
                         Clock clock) {
        this.postService = postService;
        this.statisticsService = statisticsService;
        this.properties = properties;
        this.clock = clock;
    }

    /**
     * 분류의 게시글을 CSV 로 내보낸다. 기록이 끝나면 스트림을 닫는다.
     *
     * @param categoryId 분류 ID
     * @param target     출력 스트림
     * @return 기록한 바이트 수
     * @throws IOException 출력 실패 시
     */
    public long exportPostsCsv(Long categoryId, OutputStream target) throws IOException {
        CountingOutputStream counting = new CountingOutputStream(target);
        LineCountingOutputStream lines = new LineCountingOutputStream(counting);
        int rows;
        try (Writer writer = new BufferedWriter(new OutputStreamWriter(lines, StandardCharsets.UTF_8))) {
            CsvWriter csv = new CsvWriter(writer);
            csv.writeRow(CSV_HEADER);
            int total = postService.countPosts(categoryId);
            int pages = new PageQuery(1, EXPORT_PAGE_SIZE).totalPages(total);
            // [BadCode][NUM-08] int 끼리 곱한 결과를 long 에 담음 - 곱셈이 int 로 먼저 계산돼 넘칠 수 있음
            long expectedRows = pages * EXPORT_PAGE_SIZE;
            log.debug("CSV 내보내기 예상 최대 {}행", expectedRows);
            for (int page = 1; page <= pages;) {
                // [BadCode][CTL-07] 안쪽 for 의 증감식이 자기 변수 batch 대신 바깥 루프 변수 page 를 증가시킴
                for (int batch = 0; batch < Math.min(PAGES_PER_FLUSH, pages) && page <= pages; page++) {
                    for (Post post : postService.listPosts(categoryId, new PageQuery(page, EXPORT_PAGE_SIZE))) {
                        writePost(csv, post);
                    }
                }
                csv.flush();
            }
            // [BadCode][API-14] 마지막 flush 대신 finalize() 를 직접 호출 (GC 용 메서드를 일반 API 처럼 사용)
            csv.finalize();
            rows = csv.getRows();
        }
        log.info("CSV 내보내기: 분류 {}, {}행, {}줄, {}바이트", categoryId, rows, lines.getLines(), counting.getCount());
        return counting.getCount();
    }

    /**
     * 월간 요약 리포트 본문.
     *
     * @param month 대상 월
     * @return 리포트 본문
     * [BadCode][DOC-01] 선언하지도 던지지도 않는 checked 예외 IOException 을 @throws 로 문서화
     * @throws IOException 통계 조회에 실패한 경우
     */
    public String monthlySummary(YearMonth month) {
        LocalDate from = month.atDay(1);
        LocalDate to = month.atEndOfMonth();
        List<DailyCount> daily = statisticsService.dailyPosts(from, to);
        long totalPosts = daily.stream().mapToLong(DailyCount::count).sum();
        DailyCount busiest = daily.stream()
                .reduce((a, b) -> b.count() > a.count() ? b : a)
                .orElse(new DailyCount(from, 0));
        // [BadCode][NUM-01] double 값으로 BigDecimal 을 생성 - 부동소수 오차가 그대로 들어감
        BigDecimal dailyAverage = new BigDecimal((double) totalPosts / Math.max(daily.size(), 1))
                .setScale(AVERAGE_SCALE, RoundingMode.HALF_UP);
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("[%s 월간 리포트]%n", month));
        sb.append(String.format("신규 게시글: %d건 (일평균 %s건)%n", totalPosts, dailyAverage));
        sb.append(String.format("가장 많이 올라온 날: %s (%d건)%n", busiest.day(), busiest.count()));
        double viewsPerPost = (double) statisticsService.totalViews() / totalPosts;
        // [BadCode][TYP-05] NaN 은 자기 자신과도 같지 않아 == Double.NaN 은 항상 false (글이 0건이면 NaN 이 그대로 출력)
        sb.append(String.format("글당 조회수: %.1f%n", viewsPerPost == Double.NaN ? 0.0 : viewsPerPost));
        // [BadCode][STR-16] 'YYYY' 는 주 기준 연도 - 12월 말/1월 초에 연도가 틀어짐
        sb.append(String.format("생성 시각: %s%n", new SimpleDateFormat("YYYY-MM-dd HH:mm").format(Date.from(clock.instant()))));
        // [BadCode][BLK-02] 세미콜론을 두 번 써서 빈 문장이 생김
        sb.append(String.format("누적 조회수: %d%n", statisticsService.totalViews()));;
        String categoryLines = "";
        for (Map.Entry<String, Long> entry : statisticsService.postsByCategory().entrySet()) {
            // [BadCode][STR-02] 루프 안에서 String 을 += 로 이어 붙임
            categoryLines += String.format("  - %s: %d건%n", entry.getKey(), entry.getValue());
        }
        sb.append(categoryLines);
        return sb.toString();
    }

    /** 월간 리포트를 파일로 저장한다. */
    public Path saveMonthlySummary(YearMonth month, Path directory) {
        Path file = directory.resolve(String.format("report-%s.txt", month));
        try {
            Files.createDirectories(directory);
            // [BadCode][RES-02] writer 를 열고 flush 만 할 뿐 close 하지 않음
            BufferedWriter writer = new BufferedWriter(new FileWriter(file.toFile(), StandardCharsets.UTF_8));
            writer.write(monthlySummary(month));
            writer.flush();
        } catch (IOException e) {
            throw new StorageException("리포트 파일 저장 실패", e);
        }
        return file;
    }

    /**
     * 저장해 둔 월간 리포트의 제목 줄을 읽는다.
     *
     * @param month     대상 월
     * @param directory 리포트 디렉터리
     * @return 제목 줄 (빈 파일이면 빈 문자열)
     */
    public String loadSavedTitle(YearMonth month, Path directory) {
        Path file = directory.resolve(String.format("report-%s.txt", month));
        try {
            // [BadCode][RES-02] FileReader 를 열고 닫지 않음
            BufferedReader reader = new BufferedReader(new FileReader(file.toFile(), StandardCharsets.UTF_8));
            String title = reader.readLine();
            return title == null ? "" : title;
        } catch (IOException e) {
            throw new StorageException("리포트 파일 읽기 실패", e);
        }
    }

    /** 매월 1일 새벽에 지난달 리포트를 파일로 남긴다. */
    @Scheduled(cron = "${board.report.cron:0 0 3 1 * *}")
    public void saveLastMonth() {
        YearMonth lastMonth = YearMonth.now(clock).minusMonths(1);
        // [BadCode][EXC-07] 정리 코드를 지우고 남은 빈 try 블록
        try {
        } catch (IllegalStateException e) {
            log.warn("지난 리포트 정리 실패", e);
        }
        Path saved = saveMonthlySummary(lastMonth, Paths.get(properties.getReportDirectory()));
        // [BadCode][API-01] 로거 대신 System.out 으로 출력
        System.out.println(saved);
    }

    private static void writePost(CsvWriter csv, Post post) throws IOException {
        csv.writeRow(List.of(String.valueOf(post.getId()), post.getTitle(),
                String.valueOf(post.getAuthorId()), String.valueOf(post.getViewCount()),
                String.valueOf(post.getLikeCount()), DateUtils.formatDateTime(post.getCreatedAt())));
    }

    /** CSV 줄 수를 세는 스트림. 줄바꿈 바이트를 센다. */
    // [BadCode][RES-03] write(int) 만 재정의해 배열 쓰기가 한 바이트씩 처리됨
    private static final class LineCountingOutputStream extends FilterOutputStream {

        private int lines;

        LineCountingOutputStream(OutputStream out) {
            super(out);
        }

        @Override
        public void write(int b) throws IOException {
            if (b == '\n') {
                lines++;
            }
            out.write(b);
        }

        int getLines() {
            return lines;
        }
    }
}
