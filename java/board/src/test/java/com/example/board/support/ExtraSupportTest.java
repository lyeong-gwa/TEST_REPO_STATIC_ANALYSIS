package com.example.board.support;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.board.legacy.LegacyCounts;
import com.example.board.service.CategoryNameCache;
import com.example.board.service.ExtensionLoader;
import com.example.board.service.RecentSearchService;
import com.example.board.service.ReplyCounter;
import com.example.board.service.TagSetService;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Calendar;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ExtraSupportTest {

    @TempDir
    Path tempDir;

    @Test
    void ratiosAndLabels() {
        assertTrue(new LikeRatios().describe(3, 6).startsWith("추천 비율"));
        assertEquals("[자유]", new CategoryLabels().label("자유"));
        assertEquals("a.txt", new DownloadNames().lowerName(" A.TXT "));
        int bucket = new PageBuckets().bucketOf(37L);
        assertTrue(bucket >= 0 && bucket < 10);
        assertTrue(new CommentLists().hasComments(List.of("hi")));
        assertTrue(new CommentStatusLabels().describe(1).length() > 0);
        assertEquals(3, new CommentTotals().total(new int[] {1, 2}));
        assertTrue(new ViewCompare().isSameCount(5, 5));
    }

    @Test
    void recentSearchAndTags() {
        RecentSearchService recent = new RecentSearchService();
        recent.record("  게시판 ");
        assertEquals(1, recent.latest().size());
        assertEquals(2, new TagSetService().countUnique(new String[] {"a", "b"}));
    }

    @Test
    void streamsAndArrays() {
        UploadStream stream = new UploadStream();
        stream.closeAfterUpload(stream);
        assertFalse(stream.isOpened());
        String[] tags = {"a"};
        assertTrue(new TagDiff().sameTags(tags, tags));
        assertTrue(new TagMessages().buildMessage("t", tags).startsWith("title=t"));
        TagList list = new TagList();
        new TagRenamer().renameFirst(list, "변경");
        assertEquals(2, list.getNames().length);
        assertTrue(new TagLabel("x").toString().contains("x"));
        assertFalse(new RatingSummary().hasRatings(new int[0]));
    }

    @Test
    void countersAndLocks() {
        ReadCounter views = new ReadCounter();
        views.increase();
        assertEquals(1, views.get());
        CappedCounter capped = new CappedCounter();
        capped.increase(3);
        capped.increase(-1);
        assertEquals(3, capped.get());
        BoardCounter board = new BoardCounter();
        board.increase();
        assertEquals(1, board.getTotal());
        PostTitleHolder holder = new PostTitleHolder();
        holder.setTitle("제목");
        assertEquals("제목", holder.getTitle());
        assertTrue(new NoticePager().isReady());
        assertEquals("공지", new NoticePager().getCategory());
        assertEquals(1, new PostPager().firstPage(List.of("a")).size());
        assertEquals(24, new GuestProfile("kim", 24).getAge());
    }

    @Test
    void filesAndFormats() throws IOException {
        File root = tempDir.toFile();
        File dir = new UploadDirectories().prepare(root, "free");
        assertTrue(dir.isDirectory());
        Path file = tempDir.resolve("a.bin");
        Files.write(file, new byte[] {7, 8});
        assertEquals(7, new AttachmentPeek().readFirstByte(file.toFile()));
        Path log = tempDir.resolve("upload.log");
        new UploadLog().writeLog(log.toString(), "a.bin");
        assertTrue(Files.exists(log));
        Calendar cal = Calendar.getInstance();
        cal.set(2026, Calendar.JUNE, 15);
        assertEquals(10, new PostDates().formatCreated(cal.getTime()).length());
        assertTrue(new CommentPrefix().format("kim", "hello").contains("kim"));
        assertNotNull(new RuntimeProbe().probeName());
    }

    @Test
    void servicesAndLegacy() {
        assertEquals(1, new ReplyCounter().countReplies(List.of("r")));
        assertTrue(new ExtensionLoader().isAvailable("java.lang.String"));
        assertEquals(2, CategoryNameCache.getInstance().getNames().size());
        assertEquals(1, LegacyCounts.countVisible(List.of("a", " ")));
        MemberKey key = new MemberKey("kim");
        assertEquals(key, new MemberKey("kim"));
    }

    @Test
    void adminTaskRunnerCountsJobs() throws InterruptedException {
        TaskRunner runner = new TaskRunner("admin");
        AtomicInteger recounted = new AtomicInteger();
        runner.start(TaskRunner.Job.of("recount", recounted::incrementAndGet)).join();
        runner.trigger(TaskRunner.Job.of("cleanup", () -> { }));
        assertEquals(1, recounted.get());
        assertEquals(2, runner.runCount());
        assertEquals(List.of(0, 25, 50, 75), runner.progressSteps());
    }
}
