package com.ll.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 审计日志实体类
 *
 * 功能说明:
 * - 记录用户的所有操作行为
 * - 支持操作追溯和安全审计
 * - 提供详细的操作日志分析
 * - 支持日志查询和统计
 * - 实现异常行为监控
 *
 * 作者: quanleilei
 * 创建日期: 2026-04-20
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "audit_log")
public class AuditLog implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 日志ID - 主键，自增长
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /**
     * 操作用户ID - 执行操作的用户ID
     */
    @Column(name = "user_id")
    private Long userId;

    /**
     * 操作用户名 - 执行操作的用户名
     */
    @Column(name = "username", length = 50)
    private String username;

    /**
     * 操作类型 - 用户执行的操作类型
     * LOGIN: 登录操作
     * LOGOUT: 登出操作
     * CREATE: 创建数据
     * UPDATE: 更新数据
     * DELETE: 删除数据
     * QUERY: 查询操作
     * EXPORT: 导出操作
     * IMPORT: 导入操作
     */
    @NotBlank(message = "操作类型不能为空")
    @Column(name = "operation", nullable = false, length = 100)
    private String operation;

    /**
     * 操作模块 - 操作涉及的功能模块
     * USER: 用户管理
     * POLICY: 流程策略
     * RISK: 风险管理
     * AUDIT: 审计日志
     * CONSTRAINT: 行为约束
     * SYSTEM: 系统设置
     */
    @Column(name = "module", length = 50)
    private String module;

    /**
     * 功能名称 - 具体的功能点名称
     */
    @Column(name = "function_name", length = 100)
    private String functionName;

    /**
     * 业务数据ID - 操作涉及的业务数据ID
     */
    @Column(name = "business_data", length = 100)
    private String businessData;

    /**
     * 请求方法 - HTTP 请求方法
     * GET, POST, PUT, DELETE 等
     */
    @Column(name = "request_method", length = 10)
    private String requestMethod;

    /**
     * 请求URL - 完整的请求地址
     */
    @Column(name = "request_url", length = 500)
    private String requestUrl;

    /**
     * 请求参数 - HTTP 请求参数
     * 存储 GET 参数或 POST Body
     */
    @Column(name = "request_params", columnDefinition = "TEXT")
    private String requestParams;

    /**
     * 响应结果 - HTTP 响应结果
     * 存储响应数据，用于审计追踪
     */
    @Column(name = "response_result", columnDefinition = "TEXT")
    private String responseResult;

    /**
     * IP地址 - 客户端请求的IP地址
     */
    @Column(name = "ip_address", length = 50)
    private String ipAddress;

    /**
     * 用户代理 - 客户端的 User-Agent 信息
     * 包含浏览器类型、操作系统等
     */
    @Column(name = "user_agent", columnDefinition = "TEXT")
    private String userAgent;

    /**
     * 执行时长 - 操作执行耗时（毫秒）
     * 用于性能分析
     */
    @Column(name = "execution_time")
    private Integer executionTime;

    /**
     * 状态 - 操作执行状态
     * 1: 成功
     * 0: 失败
     */
    @Column(name = "status", nullable = false)
    private Integer status = 1;

    /**
     * 错误信息 - 操作失败时的错误信息
     */
    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    /**
     * 操作时间 - 操作发生的时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "create_time", nullable = false, updatable = false)
    private LocalDateTime createTime;

    // ========== 业务方法 ==========

    /**
     * 检查操作是否成功
     * @return true: 成功, false: 失败
     */
    public boolean isSuccess() {
        return this.status != null && this.status == 1;
    }

    /**
     * 检查是否为登录操作
     * @return true: 登录操作, false: 其他操作
     */
    public boolean isLogin() {
        return "LOGIN".equals(this.operation);
    }

    /**
     * 检查是否为删除操作
     * @return true: 删除操作, false: 其他操作
     */
    public boolean isDelete() {
        return "DELETE".equals(this.operation);
    }

    /**
     * 检查是否为敏感操作
     * 敏感操作包括删除、批量操作等
     * @return true: 敏感操作, false: 普通操作
     */
    public boolean isSensitive() {
        return "DELETE".equals(this.operation) ||
               "EXPORT".equals(this.operation) ||
               "IMPORT".equals(this.operation);
    }

    /**
     * 记录失败信息
     * @param errorMessage 错误信息
     */
    public void recordFailure(String errorMessage) {
        this.status = 0;
        this.errorMessage = errorMessage;
    }

    /**
     * 记录成功信息
     * @param executionTime 执行时长（毫秒）
     */
    public void recordSuccess(Integer executionTime) {
        this.status = 1;
        this.executionTime = executionTime;
    }

    /**
     * 判断执行时长是否过长
     * @param threshold 阈值（毫秒）
     * @return true: 执行时间过长, false: 正常
     */
    public boolean isSlowExecution(int threshold) {
        return this.executionTime != null && this.executionTime > threshold;
    }
}