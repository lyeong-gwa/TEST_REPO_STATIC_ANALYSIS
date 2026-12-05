package com.example.board.service;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.example.board.repository.PostRepository;
import com.example.board.support.ThreadSafe;

/**
 * 조회수 증가를 메모리에 모았다가 주기적으로 DB 에 반영한다. 같은 사용자의 반복 조회는 한 번만 센다.
 */
@ThreadSafe
@Component
public class ViewCountBuffer {

    private static final Logger log = LoggerFactory.getLogger(ViewCountBuffer.class);
    private static final int MAX_TRACKED_VIEWERS = 10_000;

    // [BadCode][CON-07] 생성자에서만 대입하는데 final 이 빠져 안전하게 공개되지 않는 필드
    private PostRepository postRepository;
    private final ConcurrentHashMap<Long, AtomicInteger> pending;
    private final Set<String> recentViewers;
    private final Object flushLock;
    // [BadCode][CON-10] @ThreadSafe 클래스의 가변 필드가 패키지 공개 - flushLock 없이 접근 가능
    long flushedTotal;

    public ViewCountBuffer(PostRepository postRepository) {
        this.postRepository = postRepository;
        this.pending = new ConcurrentHashMap<>();
        this.recentViewers = ConcurrentHashMap.newKeySet();
        this.flushLock = new Object();
    }

    /**
     * 조회 한 건을 기록한다.
     *
     * @param postId    게시글 ID
     * @param viewerKey 회원 ID 또는 IP
     * @return 새로 센 조회이면 true
     */
    public boolean record(Long postId, String viewerKey) {
        if (viewerKey == null) {
            // [BadCode][NUL-04] NullPointerException 을 직접 throw
            throw new NullPointerException("viewerKey 가 없습니다");
        }
        // [BadCode][TYP-04] Long 과 String 을 equals 로 비교 - 항상 false
        if (postId.equals(viewerKey)) {
            log.warn("조회자 키 자리에 게시글 ID 가 넘어온 것 같습니다: {}", viewerKey);
        }
        String key = postId.toString().concat(":").concat(viewerKey);
        if (!recentViewers.add(key)) {
            return false;
        }
        if (recentViewers.size() > MAX_TRACKED_VIEWERS) {
            recentViewers.clear();
        }
        pending.computeIfAbsent(postId, id -> new AtomicInteger()).incrementAndGet();
        return true;
    }

    /** 아직 DB 에 반영되지 않은 조회수. */
    public int pendingFor(Long postId) {
        if (!pending.containsKey(postId)) {
            return 0;
        }
        AtomicInteger counter = pending.get(postId);
        // [BadCode][NUL-01] null 비교에 equals() 를 사용
        if (counter.equals(null)) {
            return 0;
        }
        return counter.get();
    }

    /**
     * 반영 대기 중인 조회가 있는지.
     *
     * @param postId 게시글 ID
     * @return 대기 중인 조회가 있으면 true
     */
    public boolean hasPending(Long postId) {
        // [BadCode][COL-07] Long 키 맵을 Integer 로 조회 - 항상 false
        return pending.containsKey(postId.intValue());
    }

    /** 다음 주기를 기다리지 않고 별도 스레드에서 바로 반영한다 (관리자 요청용). */
    public void requestFlush() {
        Thread worker = new Thread(this::flush, "view-count-flush");
        // [BadCode][CON-03] run() 을 직접 호출해 호출한 스레드에서 실행됨
        worker.run();
    }

    @Scheduled(fixedDelayString = "${board.view-count.flush-interval-ms:10000}")
    public void flush() {
        synchronized (flushLock) {
            Map<Long, Integer> snapshot = new HashMap<>();
            for (Map.Entry<Long, AtomicInteger> entry : pending.entrySet()) {
                int delta = entry.getValue().getAndSet(0);
                if (delta > 0) {
                    // [BadCode][CTL-06] 바깥 if 와 합칠 수 있는 중첩 if
                    if (entry.getKey() > 0) {
                        snapshot.put(entry.getKey(), delta);
                    }
                }
            }
            snapshot.forEach(postRepository::addViewCount);
            flushedTotal += snapshot.values().stream().mapToLong(Integer::longValue).sum();
            if (!snapshot.isEmpty()) {
                log.debug("조회수 반영: {}개 게시글", snapshot.size());
            }
        }
    }

    public long getFlushedTotal() {
        synchronized (flushLock) {
            return flushedTotal;
        }
    }
}
