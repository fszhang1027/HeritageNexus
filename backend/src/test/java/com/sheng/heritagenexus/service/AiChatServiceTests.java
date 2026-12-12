package com.sheng.heritagenexus.service;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class AiChatServiceTests {
    @Test
    void rateLimitIsPerAccountAndResets() {
        AiChatService service = new AiChatService();
        ReflectionTestUtils.setField(service, "requestsPerMinute", 1);
        assertTrue(service.allow("USER:1", 100));
        assertFalse(service.allow("USER:1", 100));
        assertTrue(service.allow("ADMIN:1", 100));
        assertTrue(service.allow("USER:1", 101));
    }
}
