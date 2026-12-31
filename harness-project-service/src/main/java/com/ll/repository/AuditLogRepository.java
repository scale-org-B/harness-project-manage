package com.ll.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ll.entity.AuditLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 审计日志数据访问层接口
 *
 * 功能说明:
 * - 提供审计日志数据的 CRUD 操作
 * - 继承 MyBatis-Plus BaseMapper 获得基础方法
 * - 支持日志的多条件查询和统计分析
 * - 提供操作行为监控相关查询
 *
 * 作者: quanleilei
 * 创建日期: 2026-04-20
 */
@Mapper
public interface AuditLogRepository extends BaseMapper<AuditLog> {

    /**
     * 根据用户ID查询操作日志
     *
     * @param userId 用户ID
     * @return 日志列表
     */
    default List<AuditLog> findByUserId(@Param("userId") Long userId) {
        return selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AuditLog>()
                .eq(AuditLog::getUserId, userId)
                .orderByDesc(AuditLog::getCreateTime)
        );
    }

    /**
     * 根据用户名查询操作日志
     *
     * @param username 用户名
     * @return 日志列表
     */
    default List<AuditLog> findByUsername(@Param("username") String username) {
        return selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AuditLog>()
                .eq(AuditLog::getUsername, username)
                .orderByDesc(AuditLog::getCreateTime)
        );
    }

    /**
     * 根据操作类型查询日志
     *
     * @param operation 操作类型
     * @return 日志列表
     */
    default List<AuditLog> findByOperation(@Param("operation") String operation) {
        return selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AuditLog>()
                .eq(AuditLog::getOperation, operation)
                .orderByDesc(AuditLog::getCreateTime)
        );
    }

    /**
     * 根据模块查询日志
     *
     * @param module 操作模块
     * @return 日志列表
     */
    default List<AuditLog> findByModule(@Param("module") String module) {
        return selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AuditLog>()
                .eq(AuditLog::getModule, module)
                .orderByDesc(AuditLog::getCreateTime)
        );
    }

    /**
     * 根据状态查询日志
     *
     * @param status 状态 (1: 成功, 0: 失败)
     * @return 日志列表
     */
    default List<AuditLog> findByStatus(@Param("status") Integer status) {
        return selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AuditLog>()
                .eq(AuditLog::getStatus, status)
                .orderByDesc(AuditLog::getCreateTime)
        );
    }

    /**
     * 查询失败的日志
     *
     * @return 失败日志列表
     */
    default List<AuditLog> findFailedLogs() {
        return selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AuditLog>()
                .eq(AuditLog::getStatus, 0)
                .orderByDesc(AuditLog::getCreateTime)
        );
    }

    /**
     * 查询敏感操作日志
     * 敏感操作包括：DELETE, EXPORT, IMPORT
     *
     * @return 敏感操作日志列表
     */
    default List<AuditLog> findSensitiveLogs() {
        return selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AuditLog>()
                .in(AuditLog::getOperation, "DELETE", "EXPORT", "IMPORT")
                .orderByDesc(AuditLog::getCreateTime)
        );
    }

    /**
     * 查询时间范围内的日志
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 日志列表
     */
    default List<AuditLog> findByTimeRange(@Param("startTime") LocalDateTime startTime,
                                            @Param("endTime") LocalDateTime endTime) {
        return selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AuditLog>()
                .ge(AuditLog::getCreateTime, startTime)
                .le(AuditLog::getCreateTime, endTime)
                .orderByDesc(AuditLog::getCreateTime)
        );
    }

    /**
     * 查询慢操作日志
     *
     * @param threshold 阈值（毫秒）
     * @return 慢操作日志列表
     */
    default List<AuditLog> findSlowOperations(@Param("threshold") Integer threshold) {
        return selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AuditLog>()
                .ge(AuditLog::getExecutionTime, threshold)
                .orderByDesc(AuditLog::getExecutionTime)
        );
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
    default IPage<AuditLog> searchLogs(Page<AuditLog> page,
                                       @Param("userId") Long userId,
                                       @Param("operation") String operation,
                                       @Param("module") String module,
                                       @Param("status") Integer status,
                                       @Param("startTime") LocalDateTime startTime,
                                       @Param("endTime") LocalDateTime endTime) {
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AuditLog> wrapper =
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AuditLog>();

        if (userId != null) {
            wrapper.eq(AuditLog::getUserId, userId);
        }

        if (operation != null && !operation.isEmpty()) {
            wrapper.eq(AuditLog::getOperation, operation);
        }

        if (module != null && !module.isEmpty()) {
            wrapper.eq(AuditLog::getModule, module);
        }

        if (status != null) {
            wrapper.eq(AuditLog::getStatus, status);
        }

        if (startTime != null) {
            wrapper.ge(AuditLog::getCreateTime, startTime);
        }

        if (endTime != null) {
            wrapper.le(AuditLog::getCreateTime, endTime);
        }

        wrapper.orderByDesc(AuditLog::getCreateTime);

        return selectPage(page, wrapper);
    }
}