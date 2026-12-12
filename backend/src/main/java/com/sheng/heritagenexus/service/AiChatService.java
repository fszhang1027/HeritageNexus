package com.sheng.heritagenexus.service;

import com.sheng.heritagenexus.service.knowledge.KnowledgeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import javax.annotation.Resource;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class AiChatService {
    @Resource
    private DoubaoClient doubao;
    @Resource
    private KnowledgeService knowledge;
    @Resource
    private ThreadPoolTaskExecutor aiExecutor;

    @Value("${ai.requests-per-minute:10}")
    private int requestsPerMinute;
    private long window;
    private final Map<String, Integer> calls = new HashMap<>();

    synchronized boolean allow(String account, long minute) {
        if (minute != window) {
            window = minute;
            calls.clear();
        }
        if (requestsPerMinute <= 0) return true;
        return calls.merge(account, 1, Integer::sum) <= requestsPerMinute;
    }

    private String check(String account, String prompt) {
        if (prompt == null || prompt.isBlank()) return "问题内容不能为空";
        if (prompt.length() > 1000) return "请将问题限制在 1000 字以内";
        if (!allow(account, TimeUnit.MILLISECONDS.toMinutes(System.currentTimeMillis()))) {
            return "提问太频繁，请稍后再试";
        }
        return null;
    }

    public Map<String, Object> chat(String account, String prompt) {
        String error = check(account, prompt);
        if (error != null) return Map.of("error", error);
        try {
            var evidence = knowledge.retrieve(prompt);
            if (!doubao.configured()) return Map.of("error", "AI 服务尚未配置", "sources", evidence.sources());
            return doubao.chat(prompt, evidence);
        } catch (Exception e) {
            log.warn("AI 问答失败，异常 {}", e.getClass().getSimpleName());
            return Map.of("error", "AI 服务暂时不可用，请稍后重试");
        }
    }

    public SseEmitter stream(String account, String prompt) {
        SseEmitter emitter = new SseEmitter(90000L);
        String error = check(account, prompt);
        if (error != null) {
            fail(emitter, error);
            return emitter;
        }
        try {
            var task = aiExecutor.submit(() -> answer(emitter, prompt));
            emitter.onTimeout(() -> {
                task.cancel(true);
                fail(emitter, "回答超时，请重试");
            });
            emitter.onError(e -> task.cancel(true));
            emitter.onCompletion(() -> task.cancel(true));
        } catch (TaskRejectedException e) {
            fail(emitter, "当前提问人数较多，请稍后再试");
        }
        return emitter;
    }

    private void answer(SseEmitter emitter, String prompt) {
        try {
            var evidence = knowledge.retrieve(prompt);
            send(emitter, "sources", evidence.sources());
            if (evidence.noMatchingActivity()) {
                send(emitter, "availability", Map.of("message", "站内暂未查到符合条件的可报名活动"));
            }
            if (!doubao.configured()) {
                fail(emitter, "AI 服务尚未配置，暂时只能检索站内资料");
                return;
            }
            doubao.stream(prompt, evidence, text -> send(emitter, "delta", Map.of("text", text)));
            send(emitter, "done", Map.of());
            emitter.complete();
        } catch (UncheckedIOException disconnected) {
            // 容器在客户端断开时结束异步请求。
        } catch (Exception e) {
            if (Thread.currentThread().isInterrupted()) return;
            log.warn("AI 流式问答失败，异常 {}", e.getClass().getSimpleName());
            fail(emitter, "回答未完成，请稍后重试");
        }
    }

    private void send(SseEmitter emitter, String event, Object data) {
        try {
            emitter.send(SseEmitter.event().name(event).data(data));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void fail(SseEmitter emitter, String message) {
        try {
            send(emitter, "error", Map.of("message", message));
            emitter.complete();
        } catch (UncheckedIOException | IllegalStateException disconnected) {
            // 请求已结束。
        }
    }
}
