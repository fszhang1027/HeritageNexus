package com.sheng.heritagenexus.common.audit;

import com.sheng.heritagenexus.common.Result;
import com.sheng.heritagenexus.common.auth.SecurityContext;
import com.sheng.heritagenexus.entity.OperationRecord;
import com.sheng.heritagenexus.mapper.OperationLogMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {
    private final OperationLogMapper mapper;

    // 在控制器边界记录结果，业务事务回滚后仍可保留失败记录。
    @Around(value = "@annotation(operation)", argNames = "point,operation")
    public Object record(ProceedingJoinPoint point, OperationLog operation) throws Throwable {
        if (!SecurityContext.isAdmin()) return point.proceed();
        var actor = SecurityContext.getCurrentUser();
        var row = new OperationRecord();
        row.setAdminId(actor.getId());
        row.setUsername(actor.getUsername());
        row.setModule(operation.module());
        row.setAction(operation.action());
        row.setCreatedAt(LocalDateTime.now());
        long start = System.nanoTime();
        try {
            Object result = point.proceed();
            row.setSuccess(result instanceof Result<?> r ? Result.SUCCESS_CODE.equals(r.getCode())
                    : result instanceof Map<?, ?> upload && Integer.valueOf(0).equals(upload.get("errno")));
            return result;
        } finally {
            row.setDurationMs(TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start));
            try {
                mapper.insert(row);
            } catch (RuntimeException e) {
                log.warn("操作日志写入失败，模块 {}，操作 {}，异常 {}", row.getModule(), row.getAction(),
                        e.getClass().getSimpleName());
            }
        }
    }
}
