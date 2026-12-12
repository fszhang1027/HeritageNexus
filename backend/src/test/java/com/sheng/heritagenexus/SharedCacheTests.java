package com.sheng.heritagenexus;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sheng.heritagenexus.common.cache.SharedCache;
import com.sheng.heritagenexus.vo.NoticeVO;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SharedCacheTests {
    private final ObjectMapper json = new ObjectMapper().findAndRegisterModules();
    private final StringRedisTemplate redis = mock(StringRedisTemplate.class);
    private final SharedCache cache = new SharedCache(redis, json, true);

    @Test
    @SuppressWarnings("unchecked")
    void storesOnlyMissesAndReadsTypedDates() throws Exception {
        ValueOperations<String, String> values = mock(ValueOperations.class);
        when(redis.opsForValue()).thenReturn(values);
        NoticeVO notice = new NoticeVO();
        notice.setTime(LocalDateTime.of(2026, 1, 1, 10, 20));
        notice.setTitle("通知");
        var list = List.of(notice);
        String key = "heritage-nexus:v1:notices";
        String payload = json.writeValueAsString(list);
        when(values.get(key)).thenReturn(null, payload);
        assertEquals(list, cache.get(SharedCache.NOTICES, () -> list));
        verify(values).set(key, payload, Duration.ofMinutes(10));
        assertEquals(list, cache.get(SharedCache.NOTICES, () -> fail("不应重复查库")));
    }

    @Test
    void redisUnavailableSkipsFurtherConnectionsButDatabaseErrorsPropagate() {
        when(redis.opsForValue()).thenThrow(new RedisConnectionFailureException("offline"));
        assertEquals(List.of(), cache.get(SharedCache.ACTIVITY, List::of));
        cache.evict(SharedCache.ACTIVITY);
        assertThrows(IllegalStateException.class, () -> cache.get(SharedCache.ACTIVITY,
                () -> { throw new IllegalStateException("database"); }));
        verify(redis, times(1)).opsForValue();
    }

    @Test
    void invalidateAfterCommitOnly() {
        TransactionSynchronizationManager.initSynchronization();
        try {
            cache.evict(SharedCache.PIE);
            verifyNoInteractions(redis);
            TransactionSynchronizationManager.getSynchronizations().forEach(sync -> sync.afterCommit());
            verify(redis).delete(List.of("heritage-nexus:v1:dashboard:pie"));
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }
}
