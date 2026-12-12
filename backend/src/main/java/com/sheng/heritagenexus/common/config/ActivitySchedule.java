package com.sheng.heritagenexus.common.config;

import com.sheng.heritagenexus.mapper.ActivityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@EnableScheduling
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.activity.schedule-enabled", matchIfMissing = true)
public class ActivitySchedule {
    private final ActivityMapper activityMapper;

    // 只推进仍开放的活动，不重新开启管理员已关闭的活动。
    @Scheduled(initialDelay = 5000, fixedDelay = 60000)
    public void advance() {
        activityMapper.advanceStatus(LocalDateTime.now());
    }
}
