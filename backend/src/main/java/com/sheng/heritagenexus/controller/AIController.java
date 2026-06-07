package com.sheng.heritagenexus.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@RestController
public class AIController {

    private static final Logger log = LoggerFactory.getLogger(AIController.class);

    private static final String API_URL = "https://ark.cn-beijing.volces.com/api/v3/chat/completions";
    private static final String API_KEY = "ca7cf786-c44d-4be9-81f7-54d5e4441cc4";

    @Resource
    private RestTemplate restTemplate;

    @PostMapping("/aiChat")
    public Map<String, Object> chat(@RequestBody Map<String, String> params) {
        String prompt = params.get("prompt");
        Map<String, Object> result = new HashMap<>();
        if (prompt == null || prompt.trim().isEmpty()) {
            result.put("error", "问题内容不能为空");
            return result;
        }
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + API_KEY);
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> message = new HashMap<>();
            message.put("role", "user");
            message.put("content", prompt);

            Map<String, Object> body = new HashMap<>();
            body.put("model", "doubao-seed-1-8-251228");
            body.put("messages", Collections.singletonList(message));

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
            Map<String, Object> response = restTemplate.postForObject(API_URL, request, Map.class);

            if (response != null && response.containsKey("choices")) {
                return response;
            } else {
                result.put("error", "豆包API返回数据异常：" + response);
                return result;
            }

        } catch (Exception e) {
            log.error("AI服务异常", e);
            result.put("error", "AI服务异常：" + e.getMessage());
            return result;
        }
    }
}
