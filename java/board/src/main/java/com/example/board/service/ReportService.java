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
            // [GoodCode][NUM-08] 한쪽을 long 으로 바꿔 long 곱셈으로 계산
            long expectedRows = (long) pages * EXPORT_PAGE_SIZE;
            log.debug("CSV 내보내기 예상 최대 {}행", expectedRows);
            for (int page = 1; page <= pages; page++) {
                // [GoodCode][CTL-07][CTL-05] 안쪽 루프는 자기 반복 변수만 사용하고 바깥 변수 page 는 건드리지 않는다
                for (Post post : postService.listPosts(categoryId, new PageQuery(page, EXPORT_PAGE_SIZE))) {
                    writePost(csv, post);
                }
                if (page % PAGES_PER_FLUSH == 0) {
                    csv.flush();
                }
            }
            // [GoodCode][API-14] 남은 내용은 flush() 로 내보낸다 (finalize 호출 없음)
            csv.flush();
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
     * [GoodCode][DOC-01] 실제로 던질 수 있는 unchecked 예외만 문서화한다
     * @throws InvalidInputException 통계 기간이 잘못된 경우
     */
    public String monthlySummary(YearMonth month) {
        LocalDate from = month.atDay(1);
        LocalDate to = month.atEndOfMonth();
        List<DailyCount> daily = statisticsService.dailyPosts(from, to);
        long totalPosts = daily.stream().mapToLong(DailyCount::count).sum();
        DailyCount busiest = daily.stream()
                .reduce((a, b) -> b.count() > a.count() ? b : a)
                .orElse(new DailyCount(from, 0));
        // [GoodCode][NUM-01] 정수 값으로 BigDecimal 을 만들어 나눈다
        BigDecimal dailyAverage = BigDecimal.valueOf(totalPosts)
                .divide(BigDecimal.valueOf(Math.max(daily.size(), 1)), AVERAGE_SCALE, RoundingMode.HALF_UP);
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("[%s 월간 리포트]%n", month));
        sb.append(String.format("신규 게시글: %d건 (일평균 %s건)%n", totalPosts, dailyAverage));
        sb.append(String.format("가장 많이 올라온 날: %s (%d건)%n", busiest.day(), busiest.count()));
        double viewsPerPost = (double) statisticsService.totalViews() / totalPosts;
        // [GoodCode][TYP-05] NaN/무한대는 Double.isNaN/isInfinite 로 검사
        sb.append(String.format("글당 조회수: %.1f%n", Double.isNaN(viewsPerPost) || Double.isInfinite(viewsPerPost) ? 0.0 : viewsPerPost));
        // [GoodCode][STR-16] 달력 연도는 'yyyy'
        sb.append(String.format("생성 시각: %s%n", new SimpleDateFormat("yyyy-MM-dd HH:mm").format(Date.from(clock.instant()))));
        // [GoodCode][BLK-02] 문장 끝 세미콜론은 하나만
        sb.append(String.format("누적 조회수: %d%n", statisticsService.totalViews()));
        for (Map.Entry<String, Long> entry : statisticsService.postsByCategory().entrySet()) {
            // [GoodCode][STR-02] 문자열을 += 로 이어 붙이지 않고 StringBuilder 에 바로 추가한다
            sb.append(String.format("  - %s: %d건%n", entry.getKey(), entry.getValue()));
        }
        return sb.toString();
    }

    /** 월간 리포트를 파일로 저장한다. */
    public Path saveMonthlySummary(YearMonth month, Path directory) {
        Path file = directory.resolve(String.format("report-%s.txt", month));
        try {
            Files.createDirectories(directory);
            // [GoodCode][RES-02] try-with-resources 로 writer 를 반드시 닫는다
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file.toFile(), StandardCharsets.UTF_8))) {
                writer.write(monthlySummary(month));
            }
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
        // [GoodCode][RES-02] try-with-resources 로 reader 를 반드시 닫는다
        try (BufferedReader reader = new BufferedReader(new FileReader(file.toFile(), StandardCharsets.UTF_8))) {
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
        // [GoodCode][EXC-07] 빈 try 블록 없이 바로 저장한다
        Path saved = saveMonthlySummary(lastMonth, Paths.get(properties.getReportDirectory()));
        // [GoodCode][API-01] System.out 대신 로거를 사용한다
        log.info("월간 리포트 저장: {}", saved);
    }

    private static void writePost(CsvWriter csv, Post post) throws IOException {
        csv.writeRow(List.of(String.valueOf(post.getId()), post.getTitle(),
                String.valueOf(post.getAuthorId()), String.valueOf(post.getViewCount()),
                String.valueOf(post.getLikeCount()), DateUtils.formatDateTime(post.getCreatedAt())));
    }

    /** CSV 줄 수를 세는 스트림. 줄바꿈 바이트를 센다. */
    // [GoodCode][RES-03] write(byte[], int, int) 도 재정의해 배열 단위로 쓴다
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

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            for (int i = off; i < off + len; i++) {
                if (b[i] == '\n') {
                    lines++;
                }
            }
            out.write(b, off, len);
        }

        int getLines() {
            return lines;
        }
    }
}
