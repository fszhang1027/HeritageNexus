package com.sheng.heritagenexus.controller;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import org.springframework.http.MediaType;
import javax.servlet.http.HttpServletResponse;

import com.sheng.heritagenexus.common.auth.SecurityContext;
import com.sheng.heritagenexus.service.AiChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class AIController {
    private final AiChatService service;

    @PostMapping("/aiChat")
    public Map<String, Object> chat(@RequestBody Map<String, String> params) {
        var user = SecurityContext.getCurrentUser();
        return service.chat(user.getRole() + ":" + user.getId(), params.get("prompt"));
    }

    @PostMapping(value = "/aiChat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@RequestBody Map<String, String> params, HttpServletResponse response) {
        var user = SecurityContext.getCurrentUser();
        response.setHeader("Cache-Control", "no-cache, no-transform");
        response.setHeader("X-Accel-Buffering", "no");
        return service.stream(user.getRole() + ":" + user.getId(), params.get("prompt"));
    }
}
