package com.example.board.service;

import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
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
        // [GoodCode][OOP-24] 객체 대신 식별자를 로그에 남김
        log.info("북마크 등록 ({}): 회원 {}, {}", notifier.channel(), memberId, bookmark.getId());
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
        // [GoodCode][COL-08] 맵의 키 타입(Long)과 같은 객체로 remove
        bookmarksByMember.remove(memberId);
        return removed.size();
    }

    public List<Bookmark> bookmarksOf(Long memberId) {
        return List.copyOf(bookmarksByMember.getOrDefault(memberId, List.of()));
    }

    /** 이 게시글이 누군가의 북마크에 들어 있는지 확인한다. */
    public boolean isBookmarked(Long postId) {
        // [GoodCode][COL-07] Map 의 키 타입(Long)으로 조회
        Integer count = countsByPost.get(postId);
        return count != null && count > 0;
    }

    /** 회원이 북마크한 서로 다른 게시글 수. */
    public int distinctPosts(Long memberId) {
        if (countsByPost.isEmpty()) {
            return 0;
        }
        // [GoodCode][STY-05] 필드와 겹치지 않는 지역 변수 이름 사용
        Map<Long, Integer> perPost = new HashMap<>();
        for (Bookmark bookmark : bookmarksOf(memberId)) {
            perPost.merge(bookmark.getPostId(), 1, Integer::sum);
        }
        return perPost.size();
    }

    /** 북마크가 모두 해제된 게시글을 뺀 회원의 북마크 목록. */
    public List<Bookmark> visibleBookmarks(Long memberId) {
        // [GoodCode][COL-05] 북마크가 모두 해제된 게시글 ID 를 실제로 모아서 사용
        Set<Long> emptyPostIds = new HashSet<>();
        countsByPost.forEach((postId, count) -> {
            if (count <= 0) {
                emptyPostIds.add(postId);
            }
        });
        return bookmarksOf(memberId).stream()
                .filter(b -> !emptyPostIds.contains(b.getPostId()))
                .collect(Collectors.toList());
    }

    /** 북마크 수가 minCount 이상인 게시글과 그 수. 게시글 번호 순이다. */
    public Map<Long, Integer> popularPosts(int minCount) {
        Map<Long, Integer> snapshot = new TreeMap<>(countsByPost);
        Map<Long, Integer> popular = new LinkedHashMap<>();
        // [GoodCode][COL-06] entrySet 으로 키와 값을 함께 순회
        for (Map.Entry<Long, Integer> entry : snapshot.entrySet()) {
            if (entry.getValue() >= minCount) {
                popular.put(entry.getKey(), entry.getValue());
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
        // [GoodCode][TYP-02] 의미 없는 instanceof 검사를 두지 않는다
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
        // [GoodCode][TYP-03] 하위 타입(IllegalArgumentException)을 먼저 검사
        if (error instanceof IllegalArgumentException) {
            log.warn("북마크 가져오기: 잘못된 게시글 번호 {}", raw);
        } else if (error instanceof RuntimeException) {
            log.warn("북마크 가져오기 오류: {} ({})", raw, error.getMessage());
        } else {
            log.error("북마크 가져오기 중 예상하지 못한 오류: {}", raw, error);
        }
    }
}
