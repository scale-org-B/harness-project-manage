package com.ll.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ll.entity.AuditLog;
import com.ll.service.AuditLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 审计日志控制器
 * API路径: /api/audit-logs
 */
@Slf4j
@RestController
@RequestMapping("/audit-logs")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    /**
     * 分页查询审计日志
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> searchLogs(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String operation,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) Integer status) {

        Map<String, Object> response = new HashMap<>();

        try {
            Page<AuditLog> pageParam = new Page<>(page, size);
            IPage<AuditLog> logPage = auditLogService.searchLogs(pageParam, userId, operation, module, status, null, null);

            response.put("success", true);
            response.put("data", logPage.getRecords());
            response.put("total", logPage.getTotal());
            response.put("page", logPage.getCurrent());
            response.put("size", logPage.getSize());

            log.info("查询审计日志成功: page={}, size={}, total={}", page, size, logPage.getTotal());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "查询审计日志失败: " + e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 获取失败日志
     */
    @GetMapping("/failed")
    public ResponseEntity<Map<String, Object>> getFailedLogs() {
        Map<String, Object> response = new HashMap<>();

        try {
            List<AuditLog> logs = auditLogService.getFailedLogs();
            response.put("success", true);
            response.put("data", logs);

            log.info("获取失败日志成功: count={}", logs.size());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取失败日志失败: " + e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 获取敏感操作日志
     */
    @GetMapping("/sensitive")
    public ResponseEntity<Map<String, Object>> getSensitiveLogs() {
        Map<String, Object> response = new HashMap<>();

        try {
            List<AuditLog> logs = auditLogService.getSensitiveLogs();
            response.put("success", true);
            response.put("data", logs);

            log.info("获取敏感操作日志成功: count={}", logs.size());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取敏感操作日志失败: " + e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 获取日志统计
     */
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getLogStatistics(@RequestParam(defaultValue = "7") int days) {
        Map<String, Object> response = new HashMap<>();

        try {
            AuditLogService.LogStatistics statistics = auditLogService.getLogStatistics(days);
            response.put("success", true);
            response.put("data", statistics);

            log.info("获取日志统计成功: days={}", days);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取日志统计失败: " + e.getMessage());
        }

        return ResponseEntity.ok(response);
    }
}