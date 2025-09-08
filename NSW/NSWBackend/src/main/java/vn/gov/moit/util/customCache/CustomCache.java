package vn.gov.moit.util.customCache;

import org.springframework.stereotype.Component;

import com.github.benmanes.caffeine.cache.*;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Component
public class CustomCache<K, V> {

    private final Map<K, Long> ttlPerKey = new ConcurrentHashMap<>();

    private final Cache<K, V> cache = Caffeine.newBuilder()
        .expireAfter(new Expiry<K, V>() {
            @Override
            public long expireAfterCreate(K key, V value, long currentTime) {
                Long ttl = ttlPerKey.get(key);
                return ttl != null ? TimeUnit.MILLISECONDS.toNanos(ttl) : TimeUnit.MINUTES.toNanos(5);
            }

            @Override
            public long expireAfterUpdate(K key, V value, long currentTime, long currentDuration) {
                return expireAfterCreate(key, value, currentTime);
            }

            @Override
            public long expireAfterRead(K key, V value, long currentTime, long currentDuration) {
                return currentDuration; // giữ nguyên TTL sau khi đọc
            }
        })
        .build();

    public void put(K key, V value, long ttlMillis) {
        ttlPerKey.put(key, ttlMillis);
        cache.put(key, value);
    }

    public V get(K key) {
        return cache.getIfPresent(key);
    }

    public void invalidate(K key) {
        cache.invalidate(key);
        ttlPerKey.remove(key);
    }

}
