package com.sheng.heritagenexus.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class OperationRecord {
    private Long id;
    private Long adminId;
    private String username;
    private String module;
    private String action;
    private boolean success;
    private long durationMs;
    private LocalDateTime createdAt;
}
