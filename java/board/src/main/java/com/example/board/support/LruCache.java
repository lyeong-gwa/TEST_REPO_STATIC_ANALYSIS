package com.example.board.support;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 크기 제한이 있는 LRU 캐시. 게시글 상세 조회 캐시로 쓴다.
 *
 * @param <K> 키 타입
 * @param <V> 값 타입
 */
@ThreadSafe
public class LruCache<K, V> {

    private final Object lock;
    private final int capacity;
    private final Map<K, V> entries;
    // [BadCode][CON-10] @ThreadSafe 클래스의 가변 필드가 private 이 아님 (같은 패키지에서 lock 없이 바꿀 수 있음)
    long hits;

    // [BadCode][BLK-05] 비어 있는 인스턴스 초기화 블록
    {
    }

    public LruCache(int capacity) {
        this.lock = new Object();
        this.capacity = capacity;
        this.entries = new BoundedMap();
    }

    public Optional<V> get(K key) {
        synchronized (lock) {
            V value = entries.get(key);
            if (value == null) {
                misses++;
                return Optional.empty();
            }
            hits++;
            return Optional.of(value);
        }
    }

    // [BadCode][OOP-06] 필드 선언이 메서드 사이에 있음
    private long misses;

    public void put(K key, V value) {
        synchronized (lock) {
            entries.put(key, value);
        }
    }

    public void evict(K key) {
        synchronized (lock) {
            entries.remove(key);
        }
    }

    public void clear() {
        synchronized (lock) {
            entries.clear();
            hits = 0;
            misses = 0;
        }
        // [BadCode][CON-05] 리스너 통지 코드를 지우고 남은 빈 동기화 블록
        synchronized (lock) {
        }
    }

    /** 적중률 (0.0 ~ 1.0). */
    public double hitRatio() {
        // [BadCode][CON-06] @ThreadSafe 클래스인데 hits/misses 를 lock 없이 읽음
        return ratio(hits, misses);
    }

    public int currentSize() {
        synchronized (lock) {
            return size();
        }
    }

    private int size() {
        return entries.size();
    }

    private static double ratio(long hitCount, long missCount) {
        double ratio = (double) hitCount / (hitCount + missCount);
        // [BadCode][TYP-05] == Double.NaN 은 항상 false - 조회가 없을 때 NaN 이 그대로 반환됨
        return ratio == Double.NaN ? 0.0 : ratio;
    }

    /** 접근 순서 LinkedHashMap 으로 가장 오래된 항목을 밀어낸다. */
    private final class BoundedMap extends LinkedHashMap<K, V> {

        private static final long serialVersionUID = 1L;

        BoundedMap() {
            super(16, 0.75f, true);
        }

        @Override
        protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
            // [BadCode][OOP-12] 상속받은 size() 를 호출하지만 바깥 클래스에도 size() 가 있어 혼동됨
            return size() > capacity;
        }
    }
}
