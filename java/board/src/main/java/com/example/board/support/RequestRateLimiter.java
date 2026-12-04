package com.example.board.support;

import java.util.HashMap;
import java.util.Map;

/**
 * 클라이언트 키(IP 등)별로 고정 시간창 안의 요청 수를 제한한다. 글쓰기/댓글 도배 방지용.
 */
@ThreadSafe
public class RequestRateLimiter {

    private final Object lock;
    private final Map<String, Window> windows;
    // [GoodCode][CON-07] 생성자에서 한 번 대입하는 설정 값은 final 로 안전하게 공개한다
    private final int maxRequests;
    private final long windowMillis;

    public RequestRateLimiter(int maxRequests, long windowMillis) {
        this.lock = new Object();
        this.windows = new HashMap<>();
        this.maxRequests = maxRequests;
        this.windowMillis = windowMillis;
    }

    /**
     * 요청을 하나 기록하고 허용 여부를 돌려준다.
     *
     * @param key       클라이언트 키
     * @param nowMillis 현재 시각 (밀리초)
     * @return 허용되면 true
     */
    // [GoodCode][CON-04] 메서드 대신 필요한 구간만 lock 으로 동기화한다
    public boolean tryAcquire(String key, long nowMillis) {
        synchronized (lock) {
            Window window = windows.computeIfAbsent(key, k -> new Window(nowMillis));
            if (nowMillis - window.startedAt >= windowMillis) {
                window.startedAt = nowMillis;
                window.count = 0;
            }
            if (window.count >= maxRequests) {
                return false;
            }
            window.count++;
            return true;
        }
    }

    /** 만료된 시간창을 정리한다. 스케줄러에서 주기적으로 호출한다. */
    public int evictExpired(long nowMillis) {
        // [BadCode][CON-05] 빈 동기화 블록 - 진행 중인 tryAcquire 를 기다리려던 흔적
        synchronized (this) {
        }
        synchronized (this) {
            int before = windows.size();
            windows.values().removeIf(w -> nowMillis - w.startedAt >= windowMillis);
            return before - windows.size();
        }
    }

    public int trackedKeys() {
        // [BadCode][CON-06] @ThreadSafe 클래스인데 windows 를 동기화 없이 읽음
        return windows.size();
    }

    /** 키 하나의 시간창 상태. 인스턴스 monitor 로 보호된다. */
    // [BadCode][OOP-10] 바깥 인스턴스를 쓰지 않는데 static 이 아닌 내부 클래스
    private final class Window {

        private long startedAt;
        private int count;

        Window(long startedAt) {
            this.startedAt = startedAt;
        }
    }
}
