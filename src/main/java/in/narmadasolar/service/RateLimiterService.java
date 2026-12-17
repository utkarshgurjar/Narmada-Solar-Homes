package in.narmadasolar.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RateLimiterService {

    private final int enquiryMax;
    private final int trackMax;
    private final long windowMillis;
    private final Map<String, Deque<Long>> buckets = new ConcurrentHashMap<>();

    public RateLimiterService(
            @Value("${app.security.rate-limit.enquiry-max-per-window:5}") int enquiryMax,
            @Value("${app.security.rate-limit.track-max-per-window:15}") int trackMax,
            @Value("${app.security.rate-limit.window-minutes:15}") int windowMinutes
    ) {
        this.enquiryMax = enquiryMax;
        this.trackMax = trackMax;
        this.windowMillis = Math.max(1, windowMinutes) * 60_000L;
    }

    public boolean allowEnquiry(String clientIp) {
        return allow("enquiry:" + safeIp(clientIp), enquiryMax);
    }

    public boolean allowTrack(String clientIp) {
        return allow("track:" + safeIp(clientIp), trackMax);
    }

    private boolean allow(String key, int limit) {
        long now = Instant.now().toEpochMilli();
        Deque<Long> timestamps = buckets.computeIfAbsent(key, k -> new ArrayDeque<>());
        synchronized (timestamps) {
            while (!timestamps.isEmpty() && (now - timestamps.peekFirst()) > windowMillis) {
                timestamps.pollFirst();
            }
            if (timestamps.size() >= limit) {
                return false;
            }
            timestamps.addLast(now);
            return true;
        }
    }

    private String safeIp(String ip) {
        return (ip == null || ip.isBlank()) ? "unknown" : ip.trim();
    }
}
