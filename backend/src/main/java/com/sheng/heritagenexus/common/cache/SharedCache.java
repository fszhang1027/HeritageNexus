package com.sheng.heritagenexus.common.cache;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import cn.hutool.core.lang.Dict;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sheng.heritagenexus.vo.CarouselVO;
import com.sheng.heritagenexus.vo.ClassifyVO;
import com.sheng.heritagenexus.vo.HomeCardVO;
import com.sheng.heritagenexus.vo.NoticeVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

/** 仅存放不含用户身份的公共查询，禁止缓存私有记录或带条件的结果。 */
@Component
public class SharedCache {
    public record Key<T>(String name, int minutes, TypeReference<T> type) {
        String redisKey() { return "heritage-nexus:v1:" + name; }
    }

    public static final Key<List<HomeCardVO>> HERITAGE = new Key<>("popular:heritage", 10, new TypeReference<>() {});
    public static final Key<List<HomeCardVO>> ACTIVITY = new Key<>("popular:activity", 5, new TypeReference<>() {});
    public static final Key<List<ClassifyVO>> CATEGORIES = new Key<>("categories", 60, new TypeReference<>() {});
    public static final Key<List<CarouselVO>> CAROUSEL = new Key<>("carousel", 30, new TypeReference<>() {});
    public static final Key<List<NoticeVO>> NOTICES = new Key<>("notices", 10, new TypeReference<>() {});
    public static final Key<Dict> COUNTS = new Key<>("dashboard:counts", 1, new TypeReference<>() {});
    public static final Key<Dict> TREND = new Key<>("dashboard:trend", 1, new TypeReference<>() {});
    public static final Key<List<Dict>> PIE = new Key<>("dashboard:pie", 1, new TypeReference<>() {});

    private static final Logger log = LoggerFactory.getLogger(SharedCache.class);
    private final StringRedisTemplate redis;
    private final ObjectMapper json;
    private final boolean enabled;
    private volatile long retryAfter;
    private final Set<String> pendingDeletes = ConcurrentHashMap.newKeySet();

    public SharedCache(StringRedisTemplate redis, ObjectMapper json,
                       @Value("${app.cache.enabled:true}") boolean enabled) {
        this.redis = redis;
        this.json = json;
        this.enabled = enabled;
    }

    public <T> T get(Key<T> key, Supplier<T> query) {
        if (!enabled || System.currentTimeMillis() < retryAfter) return query.get();
        try {
            if (pendingDeletes.contains(key.redisKey())) {
                redis.delete(key.redisKey());
                pendingDeletes.remove(key.redisKey());
            }
            String cached = redis.opsForValue().get(key.redisKey());
            if (cached != null) return json.readValue(cached, key.type());
        } catch (JsonProcessingException malformed) {
            log.warn("覆盖不可解析的缓存 {}", key.name());
        } catch (RuntimeException unavailable) {
            pause(unavailable);
            return query.get();
        }

        // 数据库异常向上传递，不重试业务查询。
        T result = query.get();
        if (result != null) {
            try {
                redis.opsForValue().set(key.redisKey(), json.writeValueAsString(result), Duration.ofMinutes(key.minutes()));
            } catch (JsonProcessingException | RuntimeException ex) {
                pause(ex);
            }
        }
        return result;
    }

    public void evict(Key<?>... keys) {
        if (!enabled) return;
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override public void afterCommit() { delete(keys); }
            });
        } else {
            delete(keys);
        }
    }

    private void delete(Key<?>[] keys) {
        List<String> names = Arrays.stream(keys).map(Key::redisKey).toList();
        pendingDeletes.addAll(names);
        if (System.currentTimeMillis() < retryAfter) return;
        try {
            redis.delete(names);
            pendingDeletes.removeAll(names);
        } catch (RuntimeException unavailable) {
            pause(unavailable);
        }
    }

    private void pause(Exception cause) {
        long now = System.currentTimeMillis();
        if (now >= retryAfter) {
            retryAfter = now + 30_000;
            log.warn("缓存暂不可用，30 秒内直接查询数据库 ({})", cause.getClass().getSimpleName());
        }
    }
}
