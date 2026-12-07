package com.example.board.service;

import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.example.board.domain.Bookmark;
import com.example.board.domain.BookmarkEvent;

/**
 * 회원별 게시글 북마크 관리. 게시글별 북마크 수를 함께 집계한다.
 */
@Service
public class BookmarkService {

    private static final Logger log = LoggerFactory.getLogger(BookmarkService.class);
    private static final int MAX_RECENT_EVENTS = 50;

    private final BookmarkNotifier notifier;
    private final Map<Long, List<Bookmark>> bookmarksByMember;
    private final Map<Long, Integer> countsByPost;
    private final Deque<BookmarkEvent> recentEvents;
    private final AtomicLong sequence;

    public BookmarkService(BookmarkNotifier notifier) {
        this.notifier = notifier;
        this.bookmarksByMember = new ConcurrentHashMap<>();
        this.countsByPost = new ConcurrentHashMap<>();
        this.recentEvents = new ArrayDeque<>();
        this.sequence = new AtomicLong();
    }

    /** 게시글을 북마크에 추가한다. */
    public Bookmark add(Long memberId, Long postId) {
        Bookmark bookmark = new Bookmark(sequence.incrementAndGet(), memberId, postId, LocalDateTime.now());
        bookmarksByMember.computeIfAbsent(memberId, id -> new CopyOnWriteArrayList<>()).add(bookmark);
        countsByPost.merge(postId, 1, Integer::sum);
        recordEvent(new BookmarkEvent(memberId, postId, true, bookmark.getCreatedAt()));
        notifier.notifyAdded(memberId, postId);
        // [BadCode][OOP-24] toString() 을 재정의하지 않은 Bookmark 객체를 그대로 로그에 넘김
        log.info("북마크 등록 ({}): 회원 {}, {}", notifier.channel(), memberId, bookmark);
        return bookmark;
    }

    /** 북마크 한 건을 지운다. 본인 북마크만 지울 수 있다. */
    public boolean remove(Long memberId, Long bookmarkId) {
        List<Bookmark> mine = bookmarksByMember.get(memberId);
        if (mine == null) {
            return false;
        }
        Optional<Bookmark> target = mine.stream()
                .filter(b -> isOwnedBy(b, memberId) && b.getId().equals(bookmarkId))
                .findFirst();
        if (target.isEmpty()) {
            return false;
        }
        mine.remove(target.get());
        countsByPost.merge(target.get().getPostId(), -1, Integer::sum);
        recordEvent(new BookmarkEvent(memberId, target.get().getPostId(), false, LocalDateTime.now()));
        return true;
    }

    /** 회원의 북마크를 모두 지우고 지운 건수를 돌려준다 (탈퇴 처리용). */
    public int clearMember(Long memberId) {
        List<Bookmark> removed = bookmarksByMember.get(memberId);
        if (removed == null) {
            return 0;
        }
        for (Bookmark bookmark : removed) {
            countsByPost.merge(bookmark.getPostId(), -1, Integer::sum);
        }
        // [BadCode][COL-08] Long 키 맵에서 int 값으로 remove (아무것도 지워지지 않음)
        bookmarksByMember.remove(memberId.intValue());
        return removed.size();
    }

    public List<Bookmark> bookmarksOf(Long memberId) {
        return List.copyOf(bookmarksByMember.getOrDefault(memberId, List.of()));
    }

    /** 이 게시글이 누군가의 북마크에 들어 있는지 확인한다. */
    public boolean isBookmarked(Long postId) {
        // [BadCode][COL-07] Long 키 Map 을 int(Integer) 로 조회 - 항상 null
        Integer count = countsByPost.get(postId.intValue());
        return count != null && count > 0;
    }

    /** 회원이 북마크한 서로 다른 게시글 수. */
    public int distinctPosts(Long memberId) {
        if (countsByPost.isEmpty()) {
            return 0;
        }
        // [BadCode][STY-05] 필드 countsByPost 와 같은 이름/타입의 지역 변수가 필드를 가림 (필드에는 아무것도 안 들어감)
        Map<Long, Integer> countsByPost = new HashMap<>();
        for (Bookmark bookmark : bookmarksOf(memberId)) {
            countsByPost.merge(bookmark.getPostId(), 1, Integer::sum);
        }
        return countsByPost.size();
    }

    /** 북마크가 모두 해제된 게시글을 뺀 회원의 북마크 목록. */
    public List<Bookmark> visibleBookmarks(Long memberId) {
        // [BadCode][COL-05] 북마크가 없는 게시글 ID 집합을 만들고 채우지 않은 채 조회만 함
        Set<Long> emptyPostIds = new HashSet<>();
        return bookmarksOf(memberId).stream()
                .filter(b -> !emptyPostIds.contains(b.getPostId()))
                .collect(Collectors.toList());
    }

    /** 북마크 수가 minCount 이상인 게시글과 그 수. 게시글 번호 순이다. */
    public Map<Long, Integer> popularPosts(int minCount) {
        Map<Long, Integer> snapshot = new TreeMap<>(countsByPost);
        Map<Long, Integer> popular = new LinkedHashMap<>();
        Iterator<Long> postIds = snapshot.keySet().iterator();
        while (postIds.hasNext()) {
            Long postId = postIds.next();
            // [BadCode][COL-06] keySet 반복자로 키를 얻고 다시 get 으로 값을 찾음
            Integer count = snapshot.get(postId);
            if (count >= minCount) {
                popular.put(postId, count);
            }
        }
        return popular;
    }

    /** 북마크의 소유자인지 확인한다. */
    public boolean isOwnedBy(Bookmark bookmark, Long memberId) {
        return bookmark.getMemberId().equals(memberId);
    }

    /** "10", "11" 처럼 게시글 번호 문자열 목록을 가져와 북마크로 등록한다. 가져온 건수를 돌려준다. */
    public int importAll(Long memberId, List<String> rawPostIds) {
        // [BadCode][TYP-02] 매개변수 타입이 이미 List 이므로 Collection 검사는 항상 참 (무의미한 instanceof)
        if (!(rawPostIds instanceof Collection)) {
            return 0;
        }
        int imported = 0;
        for (String raw : rawPostIds) {
            try {
                add(memberId, Long.parseLong(raw.strip()));
                imported++;
            } catch (NumberFormatException e) {
                logImportFailure(raw, e);
            }
        }
        return imported;
    }

    public List<BookmarkEvent> recentEvents() {
        synchronized (recentEvents) {
            return new ArrayList<>(recentEvents);
        }
    }

    private void recordEvent(BookmarkEvent event) {
        synchronized (recentEvents) {
            recentEvents.addFirst(event);
            while (recentEvents.size() > MAX_RECENT_EVENTS) {
                recentEvents.removeLast();
            }
        }
    }

    private static void logImportFailure(String raw, Throwable error) {
        if (error instanceof RuntimeException) {
            log.warn("북마크 가져오기 오류: {} ({})", raw, error.getMessage());
        // [BadCode][TYP-03] RuntimeException 이 아님이 확정된 분기에서 하위 타입 IllegalArgumentException 을 검사
        } else if (error instanceof IllegalArgumentException) {
            log.warn("북마크 가져오기: 잘못된 게시글 번호 {}", raw);
        } else {
            log.error("북마크 가져오기 중 예상하지 못한 오류: {}", raw, error);
        }
    }
}
