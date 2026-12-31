package com.ll.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 行为约束实体类
 *
 * 功能说明:
 * - 定义系统行为约束规则
 * - 配置用户行为监控和限制
 * - 支持多种约束类型配置
 * - 实现异常行为告警
 * - 提供违规记录统计
 *
 * 作者: quanleilei
 * 创建日期: 2026-04-20
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "behavior_constraint")
public class BehaviorConstraint implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 约束ID - 主键，自增长
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /**
     * 约束名称 - 约束规则的显示名称
     */
    @NotBlank(message = "约束名称不能为空")
    @Column(name = "constraint_name", nullable = false, length = 100)
    private String constraintName;

    /**
     * 约束编码 - 唯一标识，用于系统内部引用
     * 格式: CONST_类型_功能，如 CONST_LOGIN_FREQ（登录频率约束）
     */
    @NotBlank(message = "约束编码不能为空")
    @Column(name = "constraint_code", nullable = false, unique = true, length = 50)
    private String constraintCode;

    /**
     * 约束类型 - 约束规则的分类
     * FREQUENCY: 频率约束 - 限制操作频率（如登录次数）
     * PERMISSION: 权限约束 - 限制权限范围（如数据导出）
     * TIME: 时段约束 - 限制操作时间（如工作时间外禁止）
     * DATA: 数据约束 - 限制数据范围（如敏感数据）
     */
    @NotBlank(message = "约束类型不能为空")
    @Column(name = "constraint_type", nullable = false, length = 50)
    private String constraintType;

    /**
     * 目标模块 - 约束适用的功能模块
     * LOGIN: 登录模块
     * DATA_EXPORT: 数据导出
     * DATA_IMPORT: 数据导入
     * REPORT: 报表查询
     * ALL: 全部模块
     */
    @Column(name = "target_module", length = 50)
    private String targetModule;

    /**
     * 目标角色 - 约束适用的用户角色
     * 空: 适用所有角色
     * ADMIN: 仅管理员
     * USER: 仅普通用户
     */
    @Column(name = "target_role", length = 50)
    private String targetRole;

    /**
     * 规则配置 - JSON格式的详细规则配置
     * 存储具体的约束参数和条件
     * 示例: {"max_attempts":5,"time_window":300}
     */
    @NotBlank(message = "规则配置不能为空")
    @TableField(typeHandler = JacksonTypeHandler.class)
    @Column(name = "rule_config", nullable = false, columnDefinition = "TEXT")
    private String ruleConfig;

    /**
     * 告警阈值 - 触发告警的违规次数
     * 当违规次数达到此值时触发告警
     */
    @Column(name = "alert_threshold")
    private Integer alertThreshold;

    /**
     * 告警动作 - 违规时采取的告警措施
     * EMAIL: 发送邮件通知
     * SMS: 发送短信通知
     * BLOCK: 阻止操作
     * LOG: 仅记录日志
     * MULTIPLE: 多种措施组合
     */
    @Column(name = "alert_action", length = 100)
    private String alertAction;

    /**
     * 告警接收人 - 接收告警通知的人员
     * 格式: 用户ID列表，如 "1,2,3"
     */
    @Column(name = "alert_recipients", length = 500)
    private String alertRecipients;

    /**
     * 状态 - 约束规则的状态
     * 1: 启用 - 规则生效
     * 0: 停用 - 规则暂停使用
     */
    @Column(name = "status", nullable = false)
    private Integer status = 1;

    /**
     * 违规次数 - 统计该规则被违反的总次数
     */
    @Column(name = "violation_count", nullable = false)
    private Integer violationCount = 0;

    /**
     * 最后违规时间 - 最近一次违规发生的时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "last_violation_time")
    private LocalDateTime lastViolationTime;

    /**
     * 创建人ID - 创建该约束规则的用户
     */
    @Column(name = "creator_id")
    private Long creatorId;

    /**
     * 逻辑删除标志 - 0: 正常, 1: 已删除
     */
    @TableLogic
    @Column(name = "deleted", nullable = false)
    private Integer deleted = 0;

    /**
     * 创建时间 - 约束创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "create_time", nullable = false, updatable = false)
    private LocalDateTime createTime;

    /**
     * 更新时间 - 最后更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "update_time", nullable = false)
    private LocalDateTime updateTime;

    /**
     * 备注说明 - 约束相关备注信息
     */
    @Column(name = "remark", columnDefinition = "TEXT")
    private String remark;

    // ========== 业务方法 ==========

    /**
     * 检查约束是否启用
     * @return true: 启用, false: 停用
     */
    public boolean isEnabled() {
        return this.status != null && this.status == 1;
    }

    /**
     * 检查是否需要告警
     * @return true: 需要告警, false: 不需要
     */
    public boolean needAlert() {
        if (this.alertThreshold == null) {
            return false;
        }
        return this.violationCount != null && this.violationCount >= this.alertThreshold;
    }

    /**
     * 增加违规次数
     */
    public void incrementViolation() {
        if (this.violationCount == null) {
            this.violationCount = 1;
        } else {
            this.violationCount++;
        }
        this.lastViolationTime = LocalDateTime.now();
    }

    /**
     * 重置违规次数
     */
    public void resetViolationCount() {
        this.violationCount = 0;
        this.lastViolationTime = null;
    }

    /**
     * 启用约束
     */
    public void enable() {
        this.status = 1;
    }

    /**
     * 停用约束
     */
    public void disable() {
        this.status = 0;
    }

    /**
     * 检查是否需要阻止操作
     * @return true: 需要阻止, false: 不需要
     */
    public boolean shouldBlock() {
        return "BLOCK".equals(this.alertAction) || "MULTIPLE".equals(this.alertAction);
    }

    /**
     * 检查是否需要发送邮件告警
     * @return true: 需要邮件告警, false: 不需要
     */
    public boolean needEmailAlert() {
        return "EMAIL".equals(this.alertAction) || "MULTIPLE".equals(this.alertAction);
    }

    /**
     * 检查是否需要发送短信告警
     * @return true: 需要短信告警, false: 不需要
     */
    public boolean needSmsAlert() {
        return "SMS".equals(this.alertAction) || "MULTIPLE".equals(this.alertAction);
    }
}