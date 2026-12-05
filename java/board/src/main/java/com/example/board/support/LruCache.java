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
    private final Map<K, V> entries;
    // [GoodCode][CON-10] 가변 필드는 private 으로 감추고 lock 안에서만 바꾼다
    private long hits;
    // [GoodCode][OOP-06] 필드는 모두 메서드보다 위에 선언한다
    private long misses;

    // [GoodCode][BLK-05] 빈 초기화 블록 없이 생성자에서 초기화한다
    public LruCache(int capacity) {
        this.lock = new Object();
        this.entries = new BoundedMap<>(capacity);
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
        // [GoodCode][CON-05] 동기화 블록 안에 실제 초기화 작업을 둔다
        synchronized (lock) {
            entries.clear();
            hits = 0;
            misses = 0;
        }
    }

    /** 적중률 (0.0 ~ 1.0). */
    public double hitRatio() {
        // [GoodCode][CON-06] 갱신할 때와 같은 lock 으로 읽는다
        synchronized (lock) {
            return ratio(hits, misses);
        }
    }

    public int currentSize() {
        synchronized (lock) {
            return entries.size();
        }
    }

    private static double ratio(long hitCount, long missCount) {
        double ratio = (double) hitCount / (hitCount + missCount);
        // [GoodCode][TYP-05] NaN 은 Double.isNaN 으로 검사
        return Double.isNaN(ratio) ? 0.0 : ratio;
    }

    /** 접근 순서 LinkedHashMap 으로 가장 오래된 항목을 밀어낸다. */
    private static final class BoundedMap<K, V> extends LinkedHashMap<K, V> {

        private static final long serialVersionUID = 1L;

        private final int capacity;

        BoundedMap(int capacity) {
            super(16, 0.75f, true);
            this.capacity = capacity;
        }

        @Override
        protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
            // [GoodCode][OOP-12] 바깥 클래스에 같은 이름의 메서드가 없어 상속받은 size() 가 명확하다
            return size() > capacity;
        }
    }
}
