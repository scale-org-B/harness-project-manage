package com.ll.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ll.entity.AuditLog;
import com.ll.repository.AuditLogRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 审计日志服务类
 *
 * 功能说明:
 * - 审计日志记录和查询
 * - 操作行为追踪
 * - 日志统计分析
 * - 异常行为监控
 *
 * 作者: quanleilei
 * 创建日期: 2026-04-20
 */
@Slf4j
@Service
public class AuditLogService extends ServiceImpl<AuditLogRepository, AuditLog> {

    /**
     * 记录操作日志
     *
     * @param auditLog 日志对象
     */
    @Transactional(rollbackFor = Exception.class)
    public void recordLog(AuditLog auditLog) {
        // 设置创建时间
        if (auditLog.getCreateTime() == null) {
            auditLog.setCreateTime(LocalDateTime.now());
        }

        // 默认成功状态
        if (auditLog.getStatus() == null) {
            auditLog.setStatus(1);
        }

        // 保存日志
        baseMapper.insert(auditLog);

        // 记录敏感操作
        if (auditLog.isSensitive()) {
            log.warn("检测到敏感操作: user={}, operation={}, module={}",
                    auditLog.getUsername(), auditLog.getOperation(), auditLog.getModule());
        }

        // 记录失败操作
        if (!auditLog.isSuccess()) {
            log.error("操作失败: user={}, operation={}, error={}",
                    auditLog.getUsername(), auditLog.getOperation(), auditLog.getErrorMessage());
        }
    }

    /**
     * 记录成功操作
     *
     * @param userId 用户ID
     * @param username 用户名
     * @param operation 操作类型
     * @param module 操作模块
     * @param requestUrl 请求URL
     * @param executionTime 执行时长
     */
    public void recordSuccessLog(Long userId, String username, String operation,
                                 String module, String requestUrl, Integer executionTime) {
        AuditLog log = new AuditLog();
        log.setUserId(userId);
        log.setUsername(username);
        log.setOperation(operation);
        log.setModule(module);
        log.setRequestUrl(requestUrl);
        log.setExecutionTime(executionTime);
        log.setStatus(1);
        log.setCreateTime(LocalDateTime.now());

        recordLog(log);
    }

    /**
     * 记录失败操作
     *
     * @param userId 用户ID
     * @param username 用户名
     * @param operation 操作类型
     * @param module 操作模块
     * @param requestUrl 请求URL
     * @param errorMessage 错误信息
     */
    public void recordFailureLog(Long userId, String username, String operation,
                                 String module, String requestUrl, String errorMessage) {
        AuditLog log = new AuditLog();
        log.setUserId(userId);
        log.setUsername(username);
        log.setOperation(operation);
        log.setModule(module);
        log.setRequestUrl(requestUrl);
        log.setErrorMessage(errorMessage);
        log.setStatus(0);
        log.setCreateTime(LocalDateTime.now());

        recordLog(log);
    }

    /**
     * 根据用户ID查询日志
     *
     * @param userId 用户ID
     * @return 日志列表
     */
    public List<AuditLog> getLogsByUserId(Long userId) {
        return baseMapper.findByUserId(userId);
    }

    /**
     * 根据用户名查询日志
     *
     * @param username 用户名
     * @return 日志列表
     */
    public List<AuditLog> getLogsByUsername(String username) {
        return baseMapper.findByUsername(username);
    }

    /**
     * 根据操作类型查询日志
     *
     * @param operation 操作类型
     * @return 日志列表
     */
    public List<AuditLog> getLogsByOperation(String operation) {
        return baseMapper.findByOperation(operation);
    }

    /**
     * 根据模块查询日志
     *
     * @param module 操作模块
     * @return 日志列表
     */
    public List<AuditLog> getLogsByModule(String module) {
        return baseMapper.findByModule(module);
    }

    /**
     * 查询失败的日志
     *
     * @return 失败日志列表
     */
    public List<AuditLog> getFailedLogs() {
        return baseMapper.findFailedLogs();
    }

    /**
     * 查询敏感操作日志
     *
     * @return 敏感操作日志列表
     */
    public List<AuditLog> getSensitiveLogs() {
        return baseMapper.findSensitiveLogs();
    }

    /**
     * 查询慢操作日志
     *
     * @param threshold 阈值（毫秒）
     * @return 慢操作日志列表
     */
    public List<AuditLog> getSlowOperations(Integer threshold) {
        return baseMapper.findSlowOperations(threshold);
    }

    /**
     * 查询时间范围内的日志
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 日志列表
     */
    public List<AuditLog> getLogsByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        return baseMapper.findByTimeRange(startTime, endTime);
    }

    /**
     * 分页查询审计日志
     *
     * @param page 分页对象
     * @param userId 用户ID (可选)
     * @param operation 操作类型 (可选)
     * @param module 操作模块 (可选)
     * @param status 状态 (可选)
     * @param startTime 开始时间 (可选)
     * @param endTime 结束时间 (可选)
     * @return 分页结果
     */
    public IPage<AuditLog> searchLogs(Page<AuditLog> page,
                                      Long userId,
                                      String operation,
                                      String module,
                                      Integer status,
                                      LocalDateTime startTime,
                                      LocalDateTime endTime) {
        return baseMapper.searchLogs(page, userId, operation, module, status, startTime, endTime);
    }

    /**
     * 清理过期日志
     *
     * @param days 保留天数
     * @return 删除的日志数量
     */
    @Transactional(rollbackFor = Exception.class)
    public int cleanExpiredLogs(int days) {
        LocalDateTime expireTime = LocalDateTime.now().minusDays(days);

        int deletedCount = baseMapper.delete(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AuditLog>()
                .lt(AuditLog::getCreateTime, expireTime)
        );

        log.info("清理过期日志完成，删除了 {} 条记录", deletedCount);
        return deletedCount;
    }

    /**
     * 日志统计信息
     *
     * @param days 统计天数
     * @return 统计信息
     */
    public LogStatistics getLogStatistics(int days) {
        LogStatistics stats = new LogStatistics();

        LocalDateTime startTime = LocalDateTime.now().minusDays(days);

        // 总操作数
        long totalOperations = baseMapper.selectCount(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AuditLog>()
                .ge(AuditLog::getCreateTime, startTime)
        );
        stats.setTotalOperations(totalOperations);

        // 成功操作数
        long successOperations = baseMapper.selectCount(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AuditLog>()
                .ge(AuditLog::getCreateTime, startTime)
                .eq(AuditLog::getStatus, 1)
        );
        stats.setSuccessOperations(successOperations);

        // 失败操作数
        long failedOperations = baseMapper.selectCount(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AuditLog>()
                .ge(AuditLog::getCreateTime, startTime)
                .eq(AuditLog::getStatus, 0)
        );
        stats.setFailedOperations(failedOperations);

        // 敏感操作数
        stats.setSensitiveOperations(baseMapper.selectCount(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AuditLog>()
                .ge(AuditLog::getCreateTime, startTime)
                .in(AuditLog::getOperation, "DELETE", "EXPORT", "IMPORT")
        ));

        // 平均执行时间
        java.util.List<AuditLog> allLogs = baseMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AuditLog>()
                .ge(AuditLog::getCreateTime, startTime)
                .isNotNull(AuditLog::getExecutionTime)
        );

        if (!allLogs.isEmpty()) {
            double avgTime = allLogs.stream()
                .mapToInt(AuditLog::getExecutionTime)
                .average()
                .orElse(0.0);
            stats.setAverageExecutionTime(avgTime);
        }

        return stats;
    }

    /**
     * 日志统计信息类
     */
    public static class LogStatistics {
        private long totalOperations;        // 总操作数
        private long successOperations;      // 成功操作数
        private long failedOperations;       // 失败操作数
        private long sensitiveOperations;    // 敏感操作数
        private double averageExecutionTime; // 平均执行时间

        // Getters and Setters
        public long getTotalOperations() { return totalOperations; }
        public void setTotalOperations(long totalOperations) { this.totalOperations = totalOperations; }

        public long getSuccessOperations() { return successOperations; }
        public void setSuccessOperations(long successOperations) { this.successOperations = successOperations; }

        public long getFailedOperations() { return failedOperations; }
        public void setFailedOperations(long failedOperations) { this.failedOperations = failedOperations; }

        public long getSensitiveOperations() { return sensitiveOperations; }
        public void setSensitiveOperations(long sensitiveOperations) { this.sensitiveOperations = sensitiveOperations; }

        public double getAverageExecutionTime() { return averageExecutionTime; }
        public void setAverageExecutionTime(double averageExecutionTime) { this.averageExecutionTime = averageExecutionTime; }
    }
}